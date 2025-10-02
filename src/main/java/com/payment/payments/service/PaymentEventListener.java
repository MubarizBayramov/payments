package com.payment.payments.service;

import com.common.dto.PaymentRequest;
import com.common.dto.RefundMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Primary;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Service;


@Primary
@Service
@RequiredArgsConstructor
public class PaymentEventListener {

    private final PaymentWebService paymentWebService;

    @JmsListener(destination = "payment-queue")
    public void paymentListener(PaymentRequest request) {
        paymentWebService.makePayment(request);
    }

    @JmsListener(destination = "refund-queue")
    public void refundListener(RefundMessage message) {
        paymentWebService.refundPayment(message.getTransactionCode(), message.getAmount());
        System.out.println("Received refund request: " + message.getTransactionCode() + " amount=" + message.getAmount());

    }
}
