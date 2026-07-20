package com.toeic.platform.modules.rabbitmq.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.rabbitmq.email")
public class EmailQueueProperties {

    private String queueName = "email_queue";
    private String exchangeName = "email_exchange";
    private String routingKey = "email.send";
    private String deadLetterQueueName = "email_queue.dlq";
    private String deadLetterExchangeName = "email_dlx";
    private String deadLetterRoutingKey = "email.failed";
    private boolean consumerEnabled = true;
}
