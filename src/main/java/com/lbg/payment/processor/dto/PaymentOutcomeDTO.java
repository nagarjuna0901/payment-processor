package com.lbg.payment.processor.dto;

import java.time.LocalDateTime;

public record PaymentOutcomeDTO(
        String transactionId,
        String status,
        double amount,
        String debitAccountId,
        String creditAccountId,
        LocalDateTime processedAt
) {}
