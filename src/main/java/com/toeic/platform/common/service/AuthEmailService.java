package com.toeic.platform.common.service;

import com.toeic.platform.modules.auth.entity.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthEmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Value("${app.frontend.password-reset-url}")
    private String passwordResetUrl;

    @Value("${app.frontend.email-verification-url}")
    private String emailVerificationUrl;

    @Async
    public void sendPasswordResetEmail(User user, String token, OffsetDateTime expiresAt) {
        String resetLink = UriComponentsBuilder
                .fromUriString(passwordResetUrl)
                .queryParam("token", token)
                .build()
                .encode()
                .toUriString();

        send(user.getEmail(), "TOEIC Platform - Reset password",
                "Xin chào " + user.getFullName() + ",\n\n"
                        + "Bạn đã yêu cầu đặt lại mật khẩu.\n"
                        + "Link đặt lại mật khẩu: " + resetLink + "\n"
                        + "Token hết hạn lúc: " + expiresAt + "\n\n"
                        + "Nếu bạn không yêu cầu thao tác này, vui lòng bỏ qua email.");
    }

    @Async
    public void sendEmailVerificationEmail(User user, String token, OffsetDateTime expiresAt) {
        String verificationLink = UriComponentsBuilder
                .fromUriString(emailVerificationUrl)
                .queryParam("token", token)
                .build()
                .encode()
                .toUriString();

        send(user.getEmail(), "TOEIC Platform - Verify email",
                "Xin chào " + user.getFullName() + ",\n\n"
                        + "Vui lòng xác thực email bằng link sau:\n"
                        + verificationLink + "\n"
                        + "Token hết hạn lúc: " + expiresAt + "\n\n"
                        + "Nếu bạn không yêu cầu thao tác này, vui lòng bỏ qua email.");
    }

    private void send(String to, String subject, String text) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(text);
            mailSender.send(message);
        } catch (RuntimeException exception) {
            log.error("Failed to send auth email to {}", to, exception);
        }
    }
}
