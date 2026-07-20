package com.toeic.platform.modules.rabbitmq.controller;

import com.toeic.platform.common.dto.response.ApiResponse;
import com.toeic.platform.modules.rabbitmq.constant.RabbitMqConstant;
import com.toeic.platform.modules.rabbitmq.dto.request.EmailSendRequest;
import com.toeic.platform.modules.rabbitmq.dto.response.EmailQueueResponse;
import com.toeic.platform.modules.rabbitmq.service.EmailQueueService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/emails")
@RequiredArgsConstructor
@Tag(name = "Email Queue", description = "APIs nhận yêu cầu gửi email và đẩy vào RabbitMQ")
public class EmailQueueController {

    private final EmailQueueService emailQueueService;

    @PostMapping("/send-request")
    @Operation(summary = "Đẩy yêu cầu gửi email vào RabbitMQ queue")
    public ResponseEntity<ApiResponse<EmailQueueResponse>> sendEmailRequest(
            @Valid @RequestBody EmailSendRequest request
    ) {
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(ApiResponse.success(RabbitMqConstant.MSG_EMAIL_REQUEST_QUEUED,
                        emailQueueService.queueEmailRequest(request)));
    }
}
