package com.payment.payments.service;

import com.payment.payments.request.PaymentRequest;
import com.payment.payments.response.PaymentResponse;
import com.payment.payments.entity.Client;
import com.payment.payments.entity.Payment;
import com.payment.payments.repository.ClientRepository;
import com.payment.payments.repository.PaymentRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class PaymentWebService implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final ClientRepository clientRepository;

    public PaymentWebService(PaymentRepository paymentRepository, ClientRepository clientRepository) {
        this.paymentRepository = paymentRepository;
        this.clientRepository = clientRepository;
    }


    @Override
    public PaymentResponse makePayment(PaymentRequest request) {
        Client client = clientRepository.findByName(request.getClient())
                .orElseThrow(() -> new RuntimeException("Client not found"));

        Payment payment = new Payment();
        payment.setAmount(request.getAmount());
        payment.setClient(client);
        payment.setTransactionId(UUID.randomUUID().toString());
        payment.setCommission(request.getAmount() * 0.01);
        payment.setStatus("PAID");

        paymentRepository.save(payment);

        return new PaymentResponse(
                payment.getTransactionId(),
                payment.getStatus(),
                client.getName(),
                payment.getAmount()
        );
    }



    public PaymentResponse refundPayment(String transactionCode, Double refundAmount) {
        Payment originalPayment = paymentRepository.findByTransactionId(transactionCode)
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        if (refundAmount <= 0 || refundAmount > originalPayment.getAmount()) {
            throw new RuntimeException("Refund amount is invalid");
        }


        double refundCommission = refundAmount * 0.01;


        Payment refund = new Payment();
        refund.setTransactionId(UUID.randomUUID().toString());
        refund.setAmount(-refundAmount);
        refund.setCommission(-refundCommission);
        refund.setStatus("REFUNDED");
        refund.setClient(originalPayment.getClient());

        paymentRepository.save(refund);

        return new PaymentResponse(
                refund.getTransactionId(),
                refund.getStatus(),
                refund.getClient().getName(),
                refund.getAmount()
        );
    }


    public List<PaymentResponse> getAllPayments() {
        return paymentRepository.findAll().stream()
                .map(p -> new PaymentResponse(
                        p.getTransactionId(),
                        p.getStatus(),
                        p.getClient().getName(),
                        p.getAmount()
                ))
                .collect(Collectors.toList());
    }
}
