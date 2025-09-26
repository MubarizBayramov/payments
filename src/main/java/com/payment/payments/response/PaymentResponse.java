package com.payment.payments.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponse implements Serializable {

    private String transactionCode;
    private String status;
    private String client;
    private double amount;

}
