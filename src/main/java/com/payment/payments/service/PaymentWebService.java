package com.payment.payments.service;

import com.common.dto.PaymentRequest;
import com.common.dto.PaymentResponse;
import com.payment.payments.entity.Client;
import com.payment.payments.entity.Payment;
import com.payment.payments.repository.ClientRepository;
import com.payment.payments.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PaymentWebService implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final ClientRepository clientRepository;

    @Override
    public PaymentResponse makePayment(PaymentRequest request) {
        Client client = clientRepository.findByName(request.getClient())
                .orElseThrow(() -> new RuntimeException("Client not found"));


        Payment payment = new Payment();
        payment.setAmount(request.getAmount());
        payment.setClient(client);
        payment.setTransactionCode(UUID.randomUUID().toString());
        payment.setCommission(request.getAmount() * 0.01);
        payment.setStatus("PAID");
        paymentRepository.save(payment);

        return new PaymentResponse(
                payment.getTransactionCode(),
                payment.getStatus(),
                client.getName(),
                payment.getAmount()
        );
    }


    @Override
    public PaymentResponse refundPayment(String transactionCode, Double refundAmount) {
        Payment originalPayment = paymentRepository.findByTransactionCode(transactionCode)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
        if (refundAmount <= 0 || refundAmount > originalPayment.getAmount()) {
            throw new RuntimeException("Refund amount is invalid");
        }
        Payment refund = new Payment();
        refund.setTransactionCode(UUID.randomUUID().toString());
        refund.setAmount(-refundAmount);
        refund.setCommission(-refundAmount * 0.01);
        refund.setStatus("REFUNDED");
        refund.setClient(originalPayment.getClient());
        paymentRepository.save(refund);

        return new PaymentResponse(
                refund.getTransactionCode(),
                refund.getStatus(),
                refund.getClient().getName(),
                refund.getAmount()
        );
    }



    @Override
    public List<PaymentResponse> getAllPayments() {
        return paymentRepository.findAll().stream()
                .map(p -> new PaymentResponse(
                        p.getTransactionCode(),
                        p.getStatus(),
                        p.getClient().getName(),
                        p.getAmount()
                ))
                .collect(Collectors.toList());
    }
}
