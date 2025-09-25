package com.payment.payments.service;

import com.payment.payments.dto.PaymentRequest;
import com.payment.payments.dto.PaymentResponse;
import org.springframework.context.annotation.Primary;

@Primary
public class PaymentEventService implements PaymentService {

    @Override
    public PaymentResponse makePayment(PaymentRequest request) {
        return null;
    }
}
