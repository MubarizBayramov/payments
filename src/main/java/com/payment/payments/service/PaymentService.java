package com.payment.payments.service;



import com.common.dto.PaymentRequest;
import com.common.dto.PaymentResponse;

import java.util.List;

public interface PaymentService {
    PaymentResponse makePayment(PaymentRequest request);
    PaymentResponse refundPayment(String transactionCode, Double refundAmount);
    List<PaymentResponse> getAllPayments();
}
