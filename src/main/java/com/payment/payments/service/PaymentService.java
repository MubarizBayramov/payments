package com.payment.payments.service;

import com.payment.payments.request.PaymentRequest;
import com.payment.payments.response.PaymentResponse;

import java.util.List;

public interface PaymentService {
    PaymentResponse makePayment(PaymentRequest request);
    PaymentResponse refundPayment(String transactionCode, Double refundAmount);
    List<PaymentResponse> getAllPayments();
}
