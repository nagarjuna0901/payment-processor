package com.lbg.payment.processor.dto;

import lombok.Data;

import java.time.Instant;

@Data
public class PaymentEvent {
        private String paymentId;
        private String status;
        private double amount;
        private String debitAccountId;
        private String creditAccountId;
        private String currency;
        private String reference;
        private Instant timestamp;
}

