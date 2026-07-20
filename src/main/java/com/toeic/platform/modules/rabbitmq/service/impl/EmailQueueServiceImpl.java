package com.toeic.platform.modules.rabbitmq.service.impl;

import com.toeic.platform.modules.rabbitmq.dto.request.EmailSendRequest;
import com.toeic.platform.modules.rabbitmq.dto.response.EmailQueueResponse;
import com.toeic.platform.modules.rabbitmq.producer.EmailQueueProducer;
import com.toeic.platform.modules.rabbitmq.properties.EmailQueueProperties;
import com.toeic.platform.modules.rabbitmq.service.EmailQueueService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class EmailQueueServiceImpl implements EmailQueueService {

    private final EmailQueueProducer emailQueueProducer;
    private final EmailQueueProperties properties;

    @Override
    public EmailQueueResponse queueEmailRequest(EmailSendRequest request) {
        emailQueueProducer.publish(request);

        return EmailQueueResponse.builder()
                .queueName(properties.getQueueName())
                .routingKey(properties.getRoutingKey())
                .queuedAt(Instant.now())
                .build();
    }
}
