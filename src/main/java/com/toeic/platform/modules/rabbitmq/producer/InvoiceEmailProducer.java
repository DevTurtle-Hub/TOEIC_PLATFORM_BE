package com.toeic.platform.modules.rabbitmq.producer;

import com.toeic.platform.common.enumeration.ErrorCode;
import com.toeic.platform.common.exception.AppException;
import com.toeic.platform.modules.rabbitmq.dto.request.InvoiceEmailRequest;
import com.toeic.platform.modules.rabbitmq.properties.InvoiceQueueProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class InvoiceEmailProducer {

    private final RabbitTemplate rabbitTemplate;
    private final InvoiceQueueProperties properties;

    @Value("${app.rabbitmq.publish-enabled:true}")
    private boolean publishEnabled;

    public void publish(InvoiceEmailRequest request) {
        if (!publishEnabled) {
            log.info("RabbitMQ publishing is disabled. Skip invoice email transactionId={}",
                    request.getTransactionId());
            return;
        }

        try {
            rabbitTemplate.convertAndSend(properties.getExchangeName(), properties.getRoutingKey(), request);
            log.info("Published invoice email request transactionId={} queue={} routingKey={}",
                    request.getTransactionId(), properties.getQueueName(), properties.getRoutingKey());
        } catch (AmqpException exception) {
            log.error("Failed to publish invoice email request. RabbitMQ may be unavailable.", exception);
            throw new AppException(ErrorCode.MESSAGE_QUEUE_UNAVAILABLE);
        }
    }
}
