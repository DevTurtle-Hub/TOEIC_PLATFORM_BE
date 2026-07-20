package com.toeic.platform.modules.payment.dto.response;

import com.toeic.platform.modules.payment.enumeration.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentConfirmResponse {

    private Integer paymentId;
    private String transactionId;
    private PaymentStatus status;
    private boolean invoiceQueued;
    private Instant confirmedAt;
}
