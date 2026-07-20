package com.toeic.platform.modules.course.service.impl;

import com.toeic.platform.common.dto.response.PageResponse;
import com.toeic.platform.common.enumeration.ErrorCode;
import com.toeic.platform.common.exception.AppException;
import com.toeic.platform.common.utils.SecurityUtil;
import com.toeic.platform.modules.auth.entity.User;
import com.toeic.platform.modules.auth.repository.UserRepository;
import com.toeic.platform.modules.course.dto.response.EnrollmentResponse;
import com.toeic.platform.modules.course.entity.Course;
import com.toeic.platform.modules.course.entity.CourseEnrollment;
import com.toeic.platform.modules.course.enumeration.CourseStatus;
import com.toeic.platform.modules.course.repository.CourseEnrollmentRepository;
import com.toeic.platform.modules.course.repository.CourseRepository;
import com.toeic.platform.modules.course.service.CourseAccessPolicy;
import com.toeic.platform.modules.course.service.CourseLookupService;
import com.toeic.platform.modules.notification.dto.request.NotificationCreateRequest;
import com.toeic.platform.modules.notification.enumeration.NotificationType;
import com.toeic.platform.modules.notification.service.NotificationService;
import com.toeic.platform.modules.rabbitmq.dto.request.CourseEventRequest;
import com.toeic.platform.modules.rabbitmq.enumeration.CourseEventType;
import com.toeic.platform.modules.rabbitmq.producer.CourseEventProducer;
import com.toeic.platform.modules.teacher.entity.Teacher;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
public class CourseEnrollmentService {

    private final CourseRepository courseRepository;
    private final CourseEnrollmentRepository courseEnrollmentRepository;
    private final CourseLookupService lookupService;
    private final CourseAccessPolicy accessPolicy;
    private final UserRepository userRepository;
    private final CourseEventProducer courseEventProducer;
    private final NotificationService notificationService;

    @Transactional
    public EnrollmentResponse enrollFreeCourse(Integer courseId) {
        return joinCourse(courseId);
    }

    @Transactional
    public EnrollmentResponse requestEnrollment(Integer courseId) {
        return joinCourse(courseId);
    }

    private EnrollmentResponse joinCourse(Integer courseId) {
        Course course = lookupService.getCourse(courseId);
        validateCoursePublished(course);

        CourseEnrollment enrollment = upsertEnrollment(course, SecurityUtil.getCurrentUserEntity());
        syncStudentsCount(course);
        courseEventProducer.publishAfterCommit(toStudentEnrolledEvent(enrollment));
        notifyFreeEnrollment(enrollment);

        return toEnrollmentResponse(enrollment);
    }

    @Transactional
    public EnrollmentResponse enrollPaidCourseAfterPayment(Integer courseId, String studentEmail) {
        Course course = lookupService.getCourse(courseId);
        validateCoursePublished(course);

        User user = userRepository.findByEmail(studentEmail)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND, "Student account not found for paid enrollment."));

        CourseEnrollment enrollment = upsertEnrollment(course, user);
        syncStudentsCount(course);
        return toEnrollmentResponse(enrollment);
    }

    @Transactional
    public void synchronizeStudentsCount(Integer courseId) {
        Course course = lookupService.getCourse(courseId);
        syncStudentsCount(course);
    }

    @Transactional(readOnly = true)
    public PageResponse<EnrollmentResponse> getCourseEnrollments(Integer courseId, int page, int size) {
        Course course = lookupService.getCourse(courseId);
        accessPolicy.validateTeacherOwnership(course);

        Pageable pageable = createPageable(page, size);
        Page<CourseEnrollment> enrollmentPage = courseEnrollmentRepository.findByCourse(course, pageable);

        return PageResponse.<EnrollmentResponse>builder()
                .currentPage(enrollmentPage.getNumber())
                .pageSize(enrollmentPage.getSize())
                .totalElements(enrollmentPage.getTotalElements())
                .totalPages(enrollmentPage.getTotalPages())
                .data(enrollmentPage.map(this::toEnrollmentResponse).getContent())
                .build();
    }

    private CourseEnrollment upsertEnrollment(Course course, User user) {
        return courseEnrollmentRepository.findByCourseAndUser(course, user)
                .map(existing -> courseEnrollmentRepository.save(existing))
                .orElseGet(() -> {
                    CourseEnrollment enrollment = new CourseEnrollment();
                    enrollment.setCourse(course);
                    enrollment.setUser(user);
                    enrollment.setJoinedAt(OffsetDateTime.now());
                    enrollment.setProgress(0);
                    course.getEnrollments().add(enrollment);
                    return courseEnrollmentRepository.save(enrollment);
                });
    }

    private void syncStudentsCount(Course course) {
        long joinedCount = courseEnrollmentRepository.countByCourse(course);
        course.setStudentsCount(Math.toIntExact(joinedCount));
        courseRepository.save(course);
    }

    private CourseEventRequest toStudentEnrolledEvent(CourseEnrollment enrollment) {
        Course course = enrollment.getCourse();
        User student = enrollment.getUser();
        Teacher teacher = course == null ? null : course.getTeacher();
        User teacherUser = teacher == null ? null : teacher.getUser();

        return CourseEventRequest.builder()
                .type(CourseEventType.STUDENT_ENROLLED)
                .courseId(course == null ? null : course.getCourseId())
                .courseTitle(course == null ? null : course.getTitle())
                .teacherName(teacherUser == null ? null : teacherUser.getFullName())
                .teacherEmail(teacherUser == null ? null : teacherUser.getEmail())
                .studentName(student == null ? null : student.getFullName())
                .studentEmail(student == null ? null : student.getEmail())
                .build();
    }

    private void notifyFreeEnrollment(CourseEnrollment enrollment) {
        Course course = enrollment.getCourse();
        User student = enrollment.getUser();
        Teacher teacher = course == null ? null : course.getTeacher();
        User teacherUser = teacher == null ? null : teacher.getUser();
        if (course == null || student == null) {
            return;
        }

        notificationService.notifyUser(student.getUserId(), NotificationCreateRequest.builder()
                .type(NotificationType.FREE_COURSE_ENROLLED)
                .title("Đăng ký khóa học thành công")
                .message("Bạn vừa đăng ký khóa học miễn phí: " + course.getTitle() + ".")
                .linkUrl("/courses/" + course.getCourseId())
                .courseId(course.getCourseId())
                .actorUserId(teacherUser == null ? null : teacherUser.getUserId())
                .actorName(teacherUser == null ? null : teacherUser.getFullName())
                .build());

        if (teacherUser != null) {
            notificationService.notifyUser(teacherUser.getUserId(), NotificationCreateRequest.builder()
                    .type(NotificationType.STUDENT_ENROLLED)
                    .title("Có học viên mới đăng ký")
                    .message(student.getFullName() + " vừa đăng ký khóa học của bạn: " + course.getTitle() + ".")
                    .linkUrl("/teacher/courses/" + course.getCourseId() + "/enrollments")
                    .courseId(course.getCourseId())
                    .actorUserId(student.getUserId())
                    .actorName(student.getFullName())
                    .build());
        }
    }

    private EnrollmentResponse toEnrollmentResponse(CourseEnrollment enrollment) {
        User user = enrollment.getUser();
        Course course = enrollment.getCourse();
        return EnrollmentResponse.builder()
                .enrollmentId(enrollment.getEnrollmentId())
                .courseId(course == null ? null : course.getCourseId())
                .userId(user == null ? null : user.getUserId())
                .email(user == null ? null : user.getEmail())
                .fullName(user == null ? null : user.getFullName())
                .joinedAt(enrollment.getJoinedAt())
                .progress(enrollment.getProgress())
                .build();
    }

    private void validateCoursePublished(Course course) {
        if (course.getStatus() != CourseStatus.ACTIVE) {
            throw new AppException(ErrorCode.COURSE_NOT_APPROVED, "Course must be active before students can enroll.");
        }
    }

    private Pageable createPageable(int page, int size) {
        return PageRequest.of(
                Math.max(page, 0),
                Math.max(size, 1),
                Sort.by(Sort.Direction.DESC, "createdAt")
        );
    }
}
