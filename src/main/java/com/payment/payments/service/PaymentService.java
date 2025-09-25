package com.payment.payments.service;

import com.payment.payments.dto.PaymentRequest;
import com.payment.payments.dto.PaymentResponse;

public interface PaymentService {
    PaymentResponse makePayment(PaymentRequest request);
}
