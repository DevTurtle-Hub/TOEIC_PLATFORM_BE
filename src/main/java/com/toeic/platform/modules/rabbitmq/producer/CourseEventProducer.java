package com.toeic.platform.modules.rabbitmq.producer;

import com.toeic.platform.modules.rabbitmq.dto.request.CourseEventRequest;
import com.toeic.platform.modules.rabbitmq.properties.CourseEventQueueProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Component
@RequiredArgsConstructor
@Slf4j
public class CourseEventProducer {

    private final RabbitTemplate rabbitTemplate;
    private final CourseEventQueueProperties properties;

    @Value("${app.rabbitmq.publish-enabled:true}")
    private boolean publishEnabled;

    public void publishAfterCommit(CourseEventRequest request) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            publish(request);
            return;
        }

        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                publish(request);
            }
        });
    }

    public boolean publish(CourseEventRequest request) {
        if (!publishEnabled) {
            log.info("RabbitMQ publishing is disabled. Skip course event type={} courseId={}",
                    request.getType(), request.getCourseId());
            return false;
        }

        try {
            rabbitTemplate.convertAndSend(properties.getExchangeName(), properties.getRoutingKey(), request);
            log.info("Published course event type={} eventId={} courseId={}",
                    request.getType(), request.getEventId(), request.getCourseId());
            return true;
        } catch (AmqpException exception) {
            log.error("Failed to publish course event type={} courseId={}. Core transaction is kept.",
                    request.getType(), request.getCourseId(), exception);
            return false;
        }
    }
}
