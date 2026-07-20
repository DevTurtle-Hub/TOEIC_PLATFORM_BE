package com.toeic.platform.modules.rabbitmq.consumer;

import com.toeic.platform.modules.rabbitmq.dto.request.EmailSendRequest;
import com.toeic.platform.modules.rabbitmq.service.EmailDeliveryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.rabbitmq.email.consumer-enabled", havingValue = "true")
@RequiredArgsConstructor
@Slf4j
public class EmailQueueConsumer {

    private final EmailDeliveryService emailDeliveryService;

    @RabbitListener(
            queues = "${app.rabbitmq.email.queue-name:email_queue}",
            containerFactory = "rabbitListenerContainerFactory",
            autoStartup = "${app.rabbitmq.email.consumer-enabled:true}"
    )
    public void consumeEmailRequest(EmailSendRequest request) {
        log.info("Consuming email request from {} to {}", request.getSenderEmail(), request.getReceiverEmail());
        emailDeliveryService.sendEmail(request);
    }
}
