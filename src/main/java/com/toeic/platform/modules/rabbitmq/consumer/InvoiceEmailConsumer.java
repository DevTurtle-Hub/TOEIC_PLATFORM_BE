package com.toeic.platform.modules.rabbitmq.consumer;

import com.toeic.platform.modules.rabbitmq.dto.request.InvoiceEmailRequest;
import com.toeic.platform.modules.rabbitmq.service.InvoiceEmailDeliveryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "app.rabbitmq.invoice.consumer-enabled", havingValue = "true")
@RequiredArgsConstructor
@Slf4j
public class InvoiceEmailConsumer {

    private final InvoiceEmailDeliveryService invoiceEmailDeliveryService;

    @RabbitListener(
            queues = "${app.rabbitmq.invoice.queue-name:invoice_email_queue}",
            containerFactory = "rabbitListenerContainerFactory",
            autoStartup = "${app.rabbitmq.invoice.consumer-enabled:true}"
    )
    public void consumeInvoiceEmailRequest(InvoiceEmailRequest request) {
        log.info("Consuming invoice email transactionId={} student={}",
                request.getTransactionId(), request.getStudentEmail());
        invoiceEmailDeliveryService.sendInvoiceEmail(request);
    }
}
