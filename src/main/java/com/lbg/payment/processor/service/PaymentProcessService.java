package com.lbg.payment.processor.service;

import com.lbg.payment.processor.dto.PaymentEvent;
import com.lbg.payment.processor.dto.PaymentOutcomeDTO;
import com.lbg.payment.processor.model.PaymentStatus;
import com.lbg.payment.processor.exception.ValidationException;
import java.util.Optional;
import com.lbg.payment.processor.repository.PaymentStatusRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.context.event.EventListener;
import com.lbg.payment.processor.event.FinalFailureEvent;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class PaymentProcessService {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final PaymentStatusRepository repository;
    private final PaymentMetrics paymentMetrics;

    private static final String PROCESSED_TOPIC = "payments-processed";

    private static final String STATUS_PROCESSING = "PROCESSING";
    private static final String STATUS_SUCCESS = "SUCCESS";
    private static final String STATUS_FAILED = "FAILED";

    @KafkaListener(
            topics = "payments-submitted",
            containerFactory = "batchKafkaListenerContainerFactory"
    )
    public void listen(List<PaymentEvent> events) {

        log.info("Received batch of {}", events.size());
        for (PaymentEvent event : events) {
            process(event); // let exception propagate
        }
    }

    public void process(PaymentEvent event) {

        if (event == null) {
            log.warn("Received null event, skipping");
            return;
        }

        String txId = event.getPaymentId();
        log.info("Processing tx {}", txId);

        // Idempotence: if already processed successfully, skip
        Optional<PaymentStatus> existing = repository.findById(txId);
        if (existing.isPresent()) {
            String existingStatus = existing.get().getStatus();
            if (STATUS_SUCCESS.equals(existingStatus)) {
                log.info("Tx {} already processed successfully; skipping", txId);
                return;
            }
            if (STATUS_PROCESSING.equals(existingStatus)) {
                log.info("Tx {} is already in PROCESSING state; skipping duplicate processing", txId);
                return;
            }
        }

        paymentMetrics.markProcessingStart(txId);
        // Validation first: do not create retryable failure for validation errors
        validate(event);
        // Create or update status to PROCESSING (insert once, update subsequent times)
        saveOrUpdateStatus(txId, STATUS_PROCESSING, event.getDebitAccountId(), event.getCreditAccountId(),event.getAmount());
        saveOrUpdateStatus(txId, STATUS_SUCCESS, event.getDebitAccountId(), event.getCreditAccountId(), event.getAmount());
        publishOutcome(txId, STATUS_SUCCESS, event.getDebitAccountId(),event.getCreditAccountId(), event.getAmount());
        paymentMetrics.markSuccess(txId);
    }

    // 🔥 Called by ErrorHandler after retries exhausted
    public void handleFinalFailure(PaymentEvent event, Exception ex) {
        String txId = event.getPaymentId();
        log.error("Final failure for tx {}: {}", txId, ex.getMessage());
        paymentMetrics.markFailure(txId);
        saveOrUpdateStatus(txId, STATUS_FAILED, event.getDebitAccountId(), event.getCreditAccountId(),event.getAmount());
        publishOutcome(txId, STATUS_FAILED, event.getDebitAccountId(), event.getCreditAccountId(),event.getAmount());
    }

    @EventListener
    public void onFinalFailureEvent(FinalFailureEvent event) {
        Throwable cause = event.cause();
        PaymentEvent paymentEvent = event.event();
        if (paymentEvent != null) {
            Exception ex = (cause instanceof Exception) ? (Exception) cause : new Exception(cause);
            handleFinalFailure(paymentEvent, ex);
        }
    }

    private void validate(PaymentEvent event) {
        if (event.getAmount() >= 25000) {
            paymentMetrics.markHeld(event.getPaymentId());
            throw new ValidationException("Invalid amount");
        }
    }

    /**
     * Insert the record if not present; otherwise update the status/amount/lastUpdated.
     * This reduces unnecessary new inserts and keeps the entity updated.
     */
    private void saveOrUpdateStatus(String txId, String status, String debitAccountId, String creditAccountId, double amount) {
        Optional<PaymentStatus> maybe = repository.findById(txId);
        PaymentStatus ps;
        if (maybe.isPresent()) {
            ps = maybe.get();
            ps.setStatus(status);
            ps.setAmount(amount);
            ps.setLastUpdated(LocalDateTime.now());
        } else {
            ps = PaymentStatus.builder()
                    .transactionId(txId)
                    .status(status)
                    .amount(amount)
                    .debitAccountId(debitAccountId)
                    .creditAccountId(creditAccountId)
                    .lastUpdated(LocalDateTime.now())
                    .build();
        }
        repository.save(ps);
    }

    private void publishOutcome(String txId, String status, String debitAccountId, String creditAccountId, double amount) {

        PaymentOutcomeDTO dto = new PaymentOutcomeDTO(
                txId,
                status,
                amount,
                debitAccountId,
                creditAccountId,
                LocalDateTime.now()
        );

        kafkaTemplate.send(PROCESSED_TOPIC, txId, dto);
    }
}
