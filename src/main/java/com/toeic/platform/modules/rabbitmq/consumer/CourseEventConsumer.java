package com.toeic.platform.modules.rabbitmq.consumer;

import com.toeic.platform.modules.auth.entity.User;
import com.toeic.platform.modules.course.entity.Course;
import com.toeic.platform.modules.course.repository.CourseRepository;
import com.toeic.platform.modules.course.service.impl.CourseEnrollmentService;
import com.toeic.platform.modules.profile.entity.UserProfile;
import com.toeic.platform.modules.profile.repository.UserProfileRepository;
import com.toeic.platform.modules.rabbitmq.dto.request.CourseEventRequest;
import com.toeic.platform.modules.rabbitmq.dto.request.EmailSendRequest;
import com.toeic.platform.modules.rabbitmq.enumeration.CourseEventType;
import com.toeic.platform.modules.rabbitmq.producer.EmailQueueProducer;
import com.toeic.platform.modules.teacher.entity.Teacher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Component
@ConditionalOnProperty(name = "app.rabbitmq.course-event.consumer-enabled", havingValue = "true")
@RequiredArgsConstructor
@Slf4j
public class CourseEventConsumer {

    private final CourseRepository courseRepository;
    private final UserProfileRepository userProfileRepository;
    private final CourseEnrollmentService courseEnrollmentService;
    private final EmailQueueProducer emailQueueProducer;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @RabbitListener(
            queues = "${app.rabbitmq.course-event.queue-name:course_event_queue}",
            containerFactory = "rabbitListenerContainerFactory",
            autoStartup = "${app.rabbitmq.course-event.consumer-enabled:true}"
    )
    @Transactional
    public void consumeCourseEvent(CourseEventRequest request) {
        if (request.getType() == null) {
            log.warn("Ignoring course event without type eventId={}", request.getEventId());
            return;
        }

        log.info("Consuming course event type={} eventId={} courseId={}",
                request.getType(), request.getEventId(), request.getCourseId());

        switch (request.getType()) {
            case COURSE_APPROVED -> notifyStudentsAboutNewCourse(request);
            case STUDENT_ENROLLED -> handleStudentEnrolled(request);
            case PAYMENT_CONFIRMED -> handlePaymentConfirmed(request);
            case COURSE_CREATED, COURSE_UPDATED, COURSE_DELETED -> logCourseLifecycleEvent(request);
        }
    }

    private void notifyStudentsAboutNewCourse(CourseEventRequest request) {
        List<UserProfile> profiles = userProfileRepository.findByNotifyNewCoursesTrue();
        for (UserProfile profile : profiles) {
            User user = profile.getUser();
            if (user == null || user.getEmail() == null || user.getEmail().isBlank()) {
                continue;
            }

            queueEmail(
                    user.getEmail(),
                    "[TOEIC Hero] Khóa học mới đã mở: " + safe(request.getCourseTitle()),
                    "Xin chào " + safe(user.getFullName()) + ",\n\n"
                            + "Khóa học \"" + safe(request.getCourseTitle()) + "\" đã được mở trên TOEIC Hero.\n"
                            + "Giảng viên: " + safe(request.getTeacherName()) + "\n\n"
                            + "Bạn có thể đăng nhập để xem chi tiết và đăng ký học."
            );
        }
    }

    private void handleStudentEnrolled(CourseEventRequest request) {
        if (request.getCourseId() != null) {
            courseEnrollmentService.synchronizeStudentsCount(request.getCourseId());
        }
        notifyTeacherAboutEnrollment(request);
    }

    private void handlePaymentConfirmed(CourseEventRequest request) {
        if (request.getCourseId() == null || request.getStudentEmail() == null || request.getStudentEmail().isBlank()) {
            throw new IllegalArgumentException("Payment confirmed event must include courseId and studentEmail.");
        }

        courseEnrollmentService.enrollPaidCourseAfterPayment(request.getCourseId(), request.getStudentEmail());
        Course course = courseRepository.findById(request.getCourseId()).orElse(null);
        CourseEventRequest enrichedEvent = enrichEnrollmentEvent(request, course);
        notifyTeacherAboutEnrollment(enrichedEvent);
        notifyStudentAboutPaidEnrollment(enrichedEvent);
    }

    private void notifyTeacherAboutEnrollment(CourseEventRequest request) {
        if (request.getTeacherEmail() == null || request.getTeacherEmail().isBlank()) {
            return;
        }

        queueEmail(
                request.getTeacherEmail(),
                "[TOEIC Hero] Học viên mới đăng ký khóa học",
                "Xin chào " + safe(request.getTeacherName()) + ",\n\n"
                        + "Học viên " + safe(request.getStudentName()) + " (" + safe(request.getStudentEmail()) + ") "
                        + "vừa đăng ký khóa học \"" + safe(request.getCourseTitle()) + "\"."
        );
    }

    private void notifyStudentAboutPaidEnrollment(CourseEventRequest request) {
        if (request.getStudentEmail() == null || request.getStudentEmail().isBlank()) {
            return;
        }

        queueEmail(
                request.getStudentEmail(),
                "[TOEIC Hero] Bạn đã được ghi danh vào khóa học",
                "Xin chào " + safe(request.getStudentName()) + ",\n\n"
                        + "Thanh toán của bạn đã được xác nhận và bạn đã được ghi danh vào khóa học \""
                        + safe(request.getCourseTitle()) + "\".\n"
                        + "Mã giao dịch: " + safe(request.getTransactionId())
        );
    }

    private CourseEventRequest enrichEnrollmentEvent(CourseEventRequest request, Course course) {
        if (course == null) {
            return request;
        }

        Teacher teacher = course.getTeacher();
        User teacherUser = teacher == null ? null : teacher.getUser();
        return CourseEventRequest.builder()
                .eventId(request.getEventId())
                .type(CourseEventType.STUDENT_ENROLLED)
                .courseId(course.getCourseId())
                .courseTitle(course.getTitle())
                .price(request.getPrice())
                .teacherName(teacherUser == null ? request.getTeacherName() : teacherUser.getFullName())
                .teacherEmail(teacherUser == null ? request.getTeacherEmail() : teacherUser.getEmail())
                .studentName(request.getStudentName())
                .studentEmail(request.getStudentEmail())
                .transactionId(request.getTransactionId())
                .occurredAt(request.getOccurredAt())
                .build();
    }

    private void logCourseLifecycleEvent(CourseEventRequest request) {
        log.info("Course lifecycle event type={} courseId={} title={}",
                request.getType(), request.getCourseId(), request.getCourseTitle());
    }

    private void queueEmail(String receiverEmail, String subject, String body) {
        try {
            emailQueueProducer.publish(EmailSendRequest.builder()
                    .senderEmail(fromEmail)
                    .receiverEmail(receiverEmail)
                    .subject(subject)
                    .body(body)
                    .timestamp(Instant.now())
                    .build());
        } catch (RuntimeException exception) {
            log.error("Failed to queue notification email to={}", receiverEmail, exception);
        }
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}
