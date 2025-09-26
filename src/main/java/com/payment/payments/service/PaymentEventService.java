package com.payment.payments.service;

import com.payment.payments.request.PaymentRequest;
import com.payment.payments.response.PaymentResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Primary;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Service;

import java.util.List;

@Primary
@Service
@RequiredArgsConstructor
public class PaymentEventService implements PaymentService {

    private final PaymentWebService paymentWebService;

    @Override
    @JmsListener(destination = "payment-queue")
    public PaymentResponse makePayment(PaymentRequest request) {
        return paymentWebService.makePayment(request);
    }

    @Override
    @JmsListener(destination = "refund-queue")
    public PaymentResponse refundPayment(String transactionCode, Double refundAmount) {
        return paymentWebService.refundPayment(transactionCode, refundAmount);
    }

    @Override
    public List<PaymentResponse> getAllPayments() {
        return paymentWebService.getAllPayments();
    }
}
