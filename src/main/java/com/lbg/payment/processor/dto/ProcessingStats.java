package com.lbg.payment.processor.dto;

public record ProcessingStats(
        long totalProcessed,
        long totalHeld,
        long totalRejected,
        double avgProcessingTimeMs
) {}
