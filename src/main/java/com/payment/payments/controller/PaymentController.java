package com.payment.payments.controller;

import com.payment.payments.request.PaymentRequest;
import com.payment.payments.request.RefundRequest;
import com.payment.payments.response.PaymentResponse;
import com.payment.payments.service.PaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/payments")
public class PaymentController {


    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }


    @PostMapping
    public ResponseEntity<PaymentResponse> makePayment(@RequestBody PaymentRequest request) {
        return ResponseEntity.ok(paymentService.makePayment(request));
    }


    @PostMapping("/refund/{transactionCode}")
    public ResponseEntity<PaymentResponse> refundPayment(
            @PathVariable String transactionCode,
            @RequestBody RefundRequest refundRequest) {
        return ResponseEntity.ok(paymentService.refundPayment(transactionCode, refundRequest.getRefundAmount()));
    }



    @GetMapping
    public ResponseEntity<List<PaymentResponse>> getAllPayments() {
        return ResponseEntity.ok(paymentService.getAllPayments());
    }
}
