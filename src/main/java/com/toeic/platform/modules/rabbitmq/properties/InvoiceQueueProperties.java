package com.toeic.platform.modules.rabbitmq.properties;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.rabbitmq.invoice")
public class InvoiceQueueProperties {

    private String queueName = "invoice_email_queue";
    private String exchangeName = "payment_exchange";
    private String routingKey = "payment.invoice";
    private String deadLetterQueueName = "invoice_email_queue.dlq";
    private String deadLetterExchangeName = "payment_dlx";
    private String deadLetterRoutingKey = "payment.invoice.failed";
    private boolean consumerEnabled = true;
}
