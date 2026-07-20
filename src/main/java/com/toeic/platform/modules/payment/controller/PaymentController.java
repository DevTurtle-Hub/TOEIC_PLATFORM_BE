package com.toeic.platform.modules.payment.controller;

import com.toeic.platform.common.dto.response.ApiResponse;
import com.toeic.platform.modules.payment.dto.request.PaymentConfirmRequest;
import com.toeic.platform.modules.payment.dto.response.PaymentConfirmResponse;
import com.toeic.platform.modules.payment.service.PaymentConfirmationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@Tag(name = "Payment", description = "APIs xác nhận thanh toán và gửi hóa đơn qua RabbitMQ")
public class PaymentController {

    private final PaymentConfirmationService paymentConfirmationService;

    @PostMapping("/confirm")
    @Operation(summary = "Xác nhận chuyển khoản và đẩy yêu cầu gửi hóa đơn vào RabbitMQ")
    public ResponseEntity<ApiResponse<PaymentConfirmResponse>> confirmPayment(
            @Valid @RequestBody PaymentConfirmRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Payment confirmed. Invoice email has been queued.",
                paymentConfirmationService.confirmPayment(request)
        ));
    }
}
