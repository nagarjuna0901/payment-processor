package com.lbg.payment.processor.service;

import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class PaymentMetrics {

    private final AtomicLong totalProcessed = new AtomicLong();
    private final AtomicLong totalHeld = new AtomicLong();
    private final AtomicLong totalRejected = new AtomicLong();

    // txId -> startTime
    private final ConcurrentHashMap<String, Long> processingStartTime = new ConcurrentHashMap<>();

    // for avg calculation
    private final AtomicLong totalProcessingTime = new AtomicLong();

    public void markProcessingStart(String txId) {
        processingStartTime.put(txId, System.currentTimeMillis());
    }

    public void markSuccess(String txId) {
        totalProcessed.incrementAndGet();
        updateProcessingTime(txId);
    }

    public void markFailure(String txId) {
        totalRejected.incrementAndGet();
        updateProcessingTime(txId);
    }

    private void updateProcessingTime(String txId) {
        Long start = processingStartTime.remove(txId);
        if (start != null) {
            long duration = System.currentTimeMillis() - start;
            totalProcessingTime.addAndGet(duration);
        }
    }

    public long getTotalProcessed() {
        return totalProcessed.get();
    }

    public long getTotalHeld() {
        return totalHeld.get();
    }

    public long getTotalRejected() {
        return totalRejected.get();
    }

    public long getAvgProcessingTimeMs() {
        long count = totalProcessed.get() + totalRejected.get();
        return count == 0 ? 0 : totalProcessingTime.get() / count;
    }

    public void markHeld(String paymentId) {
        totalHeld.incrementAndGet();
    }
}
