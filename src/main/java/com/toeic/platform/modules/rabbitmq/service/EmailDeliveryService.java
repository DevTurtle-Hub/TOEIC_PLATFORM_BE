package com.toeic.platform.modules.rabbitmq.service;

import com.toeic.platform.modules.rabbitmq.dto.request.EmailSendRequest;

public interface EmailDeliveryService {

    void sendEmail(EmailSendRequest request);
}
