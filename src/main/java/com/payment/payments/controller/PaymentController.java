package com.payment.payments.controller;

import com.common.dto.PaymentRequest;
import com.common.dto.PaymentResponse;
import com.payment.payments.request.RefundRequest;
import com.payment.payments.service.PaymentWebService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentWebService paymentWebService;

    public PaymentController(PaymentWebService paymentWebService) {
        this.paymentWebService = paymentWebService;
    }

    @PostMapping
    public ResponseEntity<PaymentResponse> makePayment(@RequestBody PaymentRequest request) {
        return ResponseEntity.ok(paymentWebService.makePayment(request));
    }

    @PostMapping("/refund/{transactionCode}")
    public ResponseEntity<PaymentResponse> refundPayment(
            @PathVariable String transactionCode,
            @RequestBody RefundRequest refundRequest) {
        return ResponseEntity.ok(
                paymentWebService.refundPayment(transactionCode, refundRequest.getRefundAmount())
        );
    }

    @GetMapping
    public ResponseEntity<List<PaymentResponse>> getAllPayments() {
        return ResponseEntity.ok(paymentWebService.getAllPayments());
    }
}
