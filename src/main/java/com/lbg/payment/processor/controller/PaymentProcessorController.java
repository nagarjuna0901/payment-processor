package com.lbg.payment.processor.controller;

import com.lbg.payment.processor.api.PaymentProcessorAPI;
import com.lbg.payment.processor.dto.PaymentOutcomeDTO;
import com.lbg.payment.processor.dto.ProcessingStats;
import com.lbg.payment.processor.dto.ReportSummaryDTO;
import com.lbg.payment.processor.service.MetricsProviderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class PaymentProcessorController implements PaymentProcessorAPI {

    private final MetricsProviderService metricsProviderService;

    @Override
    public ResponseEntity<ProcessingStats> getMetricsSummary() {
        return ResponseEntity.ok(metricsProviderService.getProcessingStats());
    }

    @Override
    public ResponseEntity<ReportSummaryDTO> getReportsSummary(java.time.OffsetDateTime startDateTime, java.time.OffsetDateTime endDateTime)
    {
        return ResponseEntity.ok(metricsProviderService.getReportSummary());
    }


    public ResponseEntity<List<PaymentOutcomeDTO>> getAccountHistory(String accountId) {
        return ResponseEntity.ok(metricsProviderService.getAcctHistory(accountId));
    }

    public ResponseEntity<Page<PaymentOutcomeDTO>> getActivity(String status, String accountId, int page, int size, String sort) {
        return ResponseEntity.ok(metricsProviderService.getActivity(status, accountId, page, size, sort));
    }
}
