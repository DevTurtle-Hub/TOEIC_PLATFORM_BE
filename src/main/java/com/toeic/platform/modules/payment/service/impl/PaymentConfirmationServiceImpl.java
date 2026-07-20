package com.toeic.platform.modules.payment.service.impl;

import com.toeic.platform.modules.payment.dto.request.PaymentConfirmRequest;
import com.toeic.platform.modules.payment.dto.response.PaymentConfirmResponse;
import com.toeic.platform.modules.payment.entity.PaymentTransaction;
import com.toeic.platform.modules.payment.enumeration.PaymentStatus;
import com.toeic.platform.modules.payment.repository.PaymentTransactionRepository;
import com.toeic.platform.modules.payment.service.PaymentConfirmationService;
import com.toeic.platform.modules.auth.entity.User;
import com.toeic.platform.modules.auth.repository.UserRepository;
import com.toeic.platform.modules.notification.dto.request.NotificationCreateRequest;
import com.toeic.platform.modules.notification.enumeration.NotificationType;
import com.toeic.platform.modules.notification.service.NotificationService;
import com.toeic.platform.modules.rabbitmq.dto.request.InvoiceEmailRequest;
import com.toeic.platform.modules.rabbitmq.dto.request.CourseEventRequest;
import com.toeic.platform.modules.rabbitmq.enumeration.CourseEventType;
import com.toeic.platform.modules.rabbitmq.producer.CourseEventProducer;
import com.toeic.platform.modules.rabbitmq.producer.InvoiceEmailProducer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentConfirmationServiceImpl implements PaymentConfirmationService {

    private final PaymentTransactionRepository paymentTransactionRepository;
    private final UserRepository userRepository;
    private final InvoiceEmailProducer invoiceEmailProducer;
    private final CourseEventProducer courseEventProducer;
    private final NotificationService notificationService;

    @Override
    @Transactional
    public PaymentConfirmResponse confirmPayment(PaymentConfirmRequest request) {
        return paymentTransactionRepository.findByTransactionId(request.getTransactionId())
                .map(existing -> toResponse(existing, false))
                .orElseGet(() -> createPaymentAndQueueInvoice(request));
    }

    private PaymentConfirmResponse createPaymentAndQueueInvoice(PaymentConfirmRequest request) {
        Instant now = Instant.now();
        PaymentTransaction payment = new PaymentTransaction();
        payment.setTransactionId(request.getTransactionId());
        payment.setStudentEmail(request.getStudentEmail());
        payment.setStudentName(request.getStudentName());
        payment.setCourseId(request.getCourseId());
        payment.setCourseTitle(request.getCourseTitle());
        payment.setPrice(request.getPrice());
        payment.setTeacherName(request.getTeacherName());
        payment.setTeacherEmail(request.getTeacherEmail());
        payment.setStatus(PaymentStatus.CONFIRMED);
        payment.setConfirmedAt(now);
        payment.setInvoiceQueuedAt(now);

        PaymentTransaction saved = paymentTransactionRepository.save(payment);
        invoiceEmailProducer.publish(toInvoiceEmailRequest(request));
        publishPaymentConfirmedEvent(request);
        notifyPaymentConfirmed(request);

        return toResponse(saved, true);
    }

    private void notifyPaymentConfirmed(PaymentConfirmRequest request) {
        Integer courseId = parseCourseId(request.getCourseId());
        User teacher = request.getTeacherEmail() == null ? null : userRepository.findByEmail(request.getTeacherEmail()).orElse(null);
        User student = request.getStudentEmail() == null ? null : userRepository.findByEmail(request.getStudentEmail()).orElse(null);

        if (student != null) {
            notificationService.notifyUser(student.getUserId(), NotificationCreateRequest.builder()
                    .type(NotificationType.PAID_COURSE_PURCHASED)
                    .title("Mua khóa học thành công")
                    .message("Bạn vừa mua khóa học: " + request.getCourseTitle() + ".")
                    .linkUrl(courseId == null ? "/my-courses" : "/courses/" + courseId)
                    .courseId(courseId)
                    .actorUserId(teacher == null ? null : teacher.getUserId())
                    .actorName(request.getTeacherName())
                    .metadata("{\"transactionId\":\"" + request.getTransactionId() + "\"}")
                    .build());
        }

        if (teacher != null) {
            notificationService.notifyUser(teacher.getUserId(), NotificationCreateRequest.builder()
                    .type(NotificationType.STUDENT_ENROLLED)
                    .title("Có học viên mua khóa học")
                    .message(request.getStudentName() + " vừa mua khóa học của bạn: " + request.getCourseTitle() + ".")
                    .linkUrl(courseId == null ? "/teacher/courses" : "/teacher/courses/" + courseId + "/enrollments")
                    .courseId(courseId)
                    .actorUserId(student == null ? null : student.getUserId())
                    .actorName(request.getStudentName())
                    .metadata("{\"transactionId\":\"" + request.getTransactionId() + "\"}")
                    .build());
        }
    }

    private void publishPaymentConfirmedEvent(PaymentConfirmRequest request) {
        Integer courseId = parseCourseId(request.getCourseId());
        if (courseId == null) {
            log.warn("Payment confirmed but course event was skipped because courseId is not numeric: {}",
                    request.getCourseId());
            return;
        }

        courseEventProducer.publishAfterCommit(CourseEventRequest.builder()
                .type(CourseEventType.PAYMENT_CONFIRMED)
                .courseId(courseId)
                .courseTitle(request.getCourseTitle())
                .price(request.getPrice())
                .teacherName(request.getTeacherName())
                .teacherEmail(request.getTeacherEmail())
                .studentName(request.getStudentName())
                .studentEmail(request.getStudentEmail())
                .transactionId(request.getTransactionId())
                .build());
    }

    private Integer parseCourseId(String value) {
        try {
            return Integer.valueOf(value);
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private InvoiceEmailRequest toInvoiceEmailRequest(PaymentConfirmRequest request) {
        return InvoiceEmailRequest.builder()
                .studentEmail(request.getStudentEmail())
                .studentName(request.getStudentName())
                .courseId(request.getCourseId())
                .courseTitle(request.getCourseTitle())
                .price(request.getPrice())
                .teacherName(request.getTeacherName())
                .teacherEmail(request.getTeacherEmail())
                .transactionId(request.getTransactionId())
                .build();
    }

    private PaymentConfirmResponse toResponse(PaymentTransaction payment, boolean invoiceQueued) {
        return PaymentConfirmResponse.builder()
                .paymentId(payment.getPaymentId())
                .transactionId(payment.getTransactionId())
                .status(payment.getStatus())
                .invoiceQueued(invoiceQueued)
                .confirmedAt(payment.getConfirmedAt())
                .build();
    }
}
