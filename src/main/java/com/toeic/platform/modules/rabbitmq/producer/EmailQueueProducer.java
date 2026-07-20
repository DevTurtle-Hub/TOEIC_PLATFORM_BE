package com.toeic.platform.modules.rabbitmq.producer;

import com.toeic.platform.common.enumeration.ErrorCode;
import com.toeic.platform.common.exception.AppException;
import com.toeic.platform.modules.rabbitmq.dto.request.EmailSendRequest;
import com.toeic.platform.modules.rabbitmq.properties.EmailQueueProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class EmailQueueProducer {

    private final RabbitTemplate rabbitTemplate;
    private final EmailQueueProperties properties;

    @Value("${app.rabbitmq.publish-enabled:true}")
    private boolean publishEnabled;

    public void publish(EmailSendRequest request) {
        if (!publishEnabled) {
            log.info("RabbitMQ publishing is disabled. Skip email request receiver={}", request.getReceiverEmail());
            return;
        }

        try {
            rabbitTemplate.convertAndSend(properties.getExchangeName(), properties.getRoutingKey(), request);
            log.info("Published email request to exchange={} routingKey={} receiver={}",
                    properties.getExchangeName(), properties.getRoutingKey(), request.getReceiverEmail());
        } catch (AmqpException exception) {
            log.error("Failed to publish email request. RabbitMQ may be unavailable.", exception);
            throw new AppException(ErrorCode.MESSAGE_QUEUE_UNAVAILABLE);
        }
    }
}
