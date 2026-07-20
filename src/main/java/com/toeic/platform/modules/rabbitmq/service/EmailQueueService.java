package com.toeic.platform.modules.rabbitmq.service;

import com.toeic.platform.modules.rabbitmq.dto.request.EmailSendRequest;
import com.toeic.platform.modules.rabbitmq.dto.response.EmailQueueResponse;

public interface EmailQueueService {

    EmailQueueResponse queueEmailRequest(EmailSendRequest request);
}
