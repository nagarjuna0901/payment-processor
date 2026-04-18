package com.lbg.payment.processor.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

public record ReportSummaryDTO(
        Map<String, Long> statusCounts,   // e.g. SUCCESS, FAILED, HELD
        BigDecimal totalAmountProcessed,
        LocalDateTime startDate,
        LocalDateTime endDate
) {}
