package com.payment.payments.service;

import com.common.dto.PaymentRequest;
import com.common.dto.PaymentResponse;
import com.payment.payments.entity.Client;
import com.payment.payments.entity.Payment;
import com.payment.payments.repository.ClientRepository;
import com.payment.payments.repository.PaymentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PaymentWebServiceTest {

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private ClientRepository clientRepository;

    @InjectMocks
    private PaymentWebService paymentWebService;

    private Client client;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        client = new Client();
        client.setId(1L);
        client.setName("Mubariz");
    }


    @Test
    void testMakePayment_Success() {
        when(clientRepository.findByName("Mubariz")).thenReturn(Optional.of(client));

        PaymentRequest request = new PaymentRequest();
        request.setClient("Mubariz");
        request.setAmount(200.0);

        PaymentResponse response = paymentWebService.makePayment(request);

        assertNotNull(response);
        assertEquals("Mubariz", response.getClientName());
        assertEquals(200.0, response.getAmount());
        assertEquals("PAID", response.getStatus());
        assertNotNull(response.getTransactionCode());

        verify(paymentRepository, times(1)).save(any(Payment.class));
        verify(clientRepository, times(1)).findByName("Mubariz");
    }

    @Test
    void testMakePayment_ClientNotFound() {
        when(clientRepository.findByName("Unknown")).thenReturn(Optional.empty());

        PaymentRequest request = new PaymentRequest();
        request.setClient("Unknown");
        request.setAmount(100.0);

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                paymentWebService.makePayment(request)
        );

        assertEquals("Client not found", ex.getMessage());
        verify(paymentRepository, never()).save(any(Payment.class));
    }

    @Test
    void testRefundPayment_Success() {
        Payment original = new Payment();
        original.setTransactionCode("ABC123");
        original.setAmount(100.0);
        original.setClient(client);

        when(paymentRepository.findByTransactionCode("ABC123")).thenReturn(Optional.of(original));

        PaymentResponse response = paymentWebService.refundPayment("ABC123", 50.0);

        assertNotNull(response);
        assertEquals("REFUNDED", response.getStatus());
        assertEquals(-50.0, response.getAmount());
        assertEquals("Mubariz", response.getClientName());
        assertNotNull(response.getTransactionCode());

        verify(paymentRepository, times(1)).save(any(Payment.class));
        verify(paymentRepository, times(1)).findByTransactionCode("ABC123");
    }

    @Test
    void testRefundPayment_PaymentNotFound() {
        when(paymentRepository.findByTransactionCode("NOT_EXIST")).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                paymentWebService.refundPayment("NOT_EXIST", 50.0)
        );

        assertEquals("Payment not found", ex.getMessage());
        verify(paymentRepository, never()).save(any(Payment.class));
    }

    @Test
    void testRefundPayment_InvalidAmount() {
        Payment original = new Payment();
        original.setTransactionCode("ABC123");
        original.setAmount(100.0);
        original.setClient(client);

        when(paymentRepository.findByTransactionCode("ABC123")).thenReturn(Optional.of(original));

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                paymentWebService.refundPayment("ABC123", 200.0)
        );

        assertEquals("Refund amount is invalid", ex.getMessage());
        verify(paymentRepository, never()).save(any(Payment.class));
    }


    @Test
    void testGetAllPayments() {
        Payment p1 = new Payment();
        p1.setTransactionCode("T1");
        p1.setAmount(100.0);
        p1.setStatus("PAID");
        p1.setClient(client);

        Payment p2 = new Payment();
        p2.setTransactionCode("T2");
        p2.setAmount(50.0);
        p2.setStatus("PAID");
        p2.setClient(client);

        when(paymentRepository.findAll()).thenReturn(Arrays.asList(p1, p2));

        List<PaymentResponse> payments = paymentWebService.getAllPayments();

        assertEquals(2, payments.size());
        assertEquals("T1", payments.get(0).getTransactionCode());
        assertEquals("T2", payments.get(1).getTransactionCode());

        verify(paymentRepository, times(1)).findAll();
    }
}
