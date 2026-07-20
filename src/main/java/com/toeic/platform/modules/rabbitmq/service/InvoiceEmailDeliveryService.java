package com.toeic.platform.modules.rabbitmq.service;

import com.toeic.platform.modules.rabbitmq.dto.request.InvoiceEmailRequest;

public interface InvoiceEmailDeliveryService {

    void sendInvoiceEmail(InvoiceEmailRequest request);
}
