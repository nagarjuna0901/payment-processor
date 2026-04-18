package com.lbg.payment.processor.model;

import lombok.*;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "payment_status")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentStatus {
    @Id
    private String transactionId;
    private String status;
    private double amount;
    private LocalDateTime lastUpdated;
    private String debitAccountId;
    private String creditAccountId;
}

