package com.lbg.payment.processor.service;

import com.lbg.payment.processor.dto.PaymentOutcomeDTO;
import com.lbg.payment.processor.dto.ProcessingStats;
import com.lbg.payment.processor.dto.ReportSummaryDTO;
import com.lbg.payment.processor.model.PaymentStatus;
import com.lbg.payment.processor.model.PaymentStatusAgg;
import com.lbg.payment.processor.repository.PaymentStatusRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

@Service
@RequiredArgsConstructor
public class MetricsProviderService {

    private final PaymentMetrics  paymentMetrics;
    private final PaymentStatusRepository paymentStatusRepository;

     public ProcessingStats getProcessingStats() {
        return new ProcessingStats(paymentMetrics.getTotalProcessed(), paymentMetrics.getTotalHeld(), paymentMetrics.getTotalRejected(), paymentMetrics.getAvgProcessingTimeMs());
    }

    public ReportSummaryDTO getReportSummary() {
        List<PaymentStatusAgg> paymentStatusAggs = paymentStatusRepository.getAggregates(LocalDateTime.now(), LocalDateTime.now());

        Map<String, Long> map = new HashMap<>();
        AtomicReference<BigDecimal> totalProcessed = new AtomicReference<>(new BigDecimal("0"));

        paymentStatusAggs.forEach(agg -> {
            map.put(agg.getStatus(), agg.getTotalCount());
            totalProcessed.updateAndGet(v -> v.add(agg.getTotalAmount()));
        });
        return new ReportSummaryDTO(map, totalProcessed.get(), LocalDateTime.now(),LocalDateTime.now());
    }

    public List<PaymentOutcomeDTO> getAcctHistory(String accountId) {
        List<PaymentStatus> paymentStatuses = paymentStatusRepository.findByAccountId(accountId);
        return paymentStatuses.stream().map(ps ->
                new PaymentOutcomeDTO(ps.getTransactionId(),ps.getStatus(), ps.getAmount(),  ps.getDebitAccountId(),ps.getCreditAccountId(),ps.getLastUpdated())).toList();

    }


    public Page<PaymentOutcomeDTO> getActivity(String status, String accountId, int page, int size, String sort) {
        if (accountId == null || accountId.isBlank()) {
            throw new IllegalArgumentException("accountId is required");
        }

        // Determine sort: expected format "field,asc" or "field,desc". Default: lastUpdated,desc
        Sort sortObj;
        if (sort == null || sort.isBlank()) {
            sortObj = Sort.by(Sort.Direction.DESC, "lastUpdated");
        } else {
            String[] parts = sort.split(",");
            String prop = parts[0].trim();
            Sort.Direction dir = Sort.Direction.DESC;
            if (parts.length > 1) {
                try {
                    dir = Sort.Direction.fromString(parts[1].trim());
                } catch (IllegalArgumentException e) {
                    dir = Sort.Direction.DESC;
                }
            }
            sortObj = Sort.by(dir, prop);
        }

        Pageable pageable = PageRequest.of(Math.max(0, page), Math.max(1, size), sortObj);

        Page<PaymentStatus> results = paymentStatusRepository.findByStatusAndAccountId(status == null || status.isBlank() ? null : status, accountId, pageable);

        return results.map(ps -> new PaymentOutcomeDTO(ps.getTransactionId(), ps.getStatus(), ps.getAmount(), ps.getDebitAccountId(), ps.getCreditAccountId(), ps.getLastUpdated()));
    }
}
