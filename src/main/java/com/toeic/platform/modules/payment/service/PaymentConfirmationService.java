package com.toeic.platform.modules.payment.service;

import com.toeic.platform.modules.payment.dto.request.PaymentConfirmRequest;
import com.toeic.platform.modules.payment.dto.response.PaymentConfirmResponse;

public interface PaymentConfirmationService {

    PaymentConfirmResponse confirmPayment(PaymentConfirmRequest request);
}
