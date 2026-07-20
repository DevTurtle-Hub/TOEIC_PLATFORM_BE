package com.toeic.platform.modules.rabbitmq.service.impl;

import com.toeic.platform.modules.rabbitmq.dto.request.EmailSendRequest;
import com.toeic.platform.modules.rabbitmq.service.EmailDeliveryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailDeliveryServiceImpl implements EmailDeliveryService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Override
    public void sendEmail(EmailSendRequest request) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setReplyTo(request.getSenderEmail());
        message.setTo(request.getReceiverEmail());
        message.setSubject(request.getSubject());
        message.setText(buildEmailBody(request));

        mailSender.send(message);
        log.info("Sent queued email to {}", request.getReceiverEmail());
    }

    private String buildEmailBody(EmailSendRequest request) {
        return "Tin nhắn từ học viên: " + request.getSenderEmail() + "\n"
                + "Thời gian gửi từ client: " + request.getTimestamp() + "\n\n"
                + request.getBody();
    }
}
