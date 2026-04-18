package com.lbg.payment.processor.producer;

import com.lbg.payment.processor.dto.PaymentEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.time.Instant;
import java.util.Random;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class KafkaSamplePublisher {

    private final KafkaTemplate<String, PaymentEvent> kafkaTemplate;

    @Value("${payment.processor.sample-topic:payments-submitted}")
    private String topic;

    @Value("${payment.processor.publish-on-startup:false}")
    private boolean publishOnStartup;

    /**
     * Send 'count' random PaymentEvent messages to configured topic.
     */
    private static final Random RANDOM = new Random();

    public void sendSampleEvents(int count) {
        for (int i = 0; i < count; i++) {
            PaymentEvent event = new PaymentEvent();
            event.setPaymentId(UUID.randomUUID().toString());
            event.setStatus(RANDOM.nextBoolean() ? "SUCCESS" : "FAILED");
            event.setAmount(Math.round((RANDOM.nextDouble() * 10000.0) * 100.0) / 100.0);
            event.setDebitAccountId("DEBIT-" + (1000 + RANDOM.nextInt(9000)));
            event.setCreditAccountId("CREDIT-" + (1000 + RANDOM.nextInt(9000)));
            event.setCurrency(RANDOM.nextBoolean() ? "GBP" : "USD");
            event.setReference("Ref-" + (10000 + RANDOM.nextInt(90000)));
            event.setTimestamp(Instant.now());

            try {
                kafkaTemplate.send(topic, event.getPaymentId(), event)
                        .whenComplete((result, ex) -> {
                            if (ex != null) {
                                log.error("Failed to send event {} to topic {}", event.getPaymentId(), topic, ex);
                            } else {
                                log.info("Sent event {} to topic {} partition={} offset={}",
                                        event.getPaymentId(), topic,
                                        result.getRecordMetadata().partition(),
                                        result.getRecordMetadata().offset());
                            }
                        });
            } catch (Exception e) {
                log.error("Exception while publishing event {}", event.getPaymentId(), e);
            }
        }
    }

    @PostConstruct
    void maybePublishOnStartup() {
        if (publishOnStartup) {
            log.info("publish-on-startup is enabled - publishing 20 sample events to topic {}", topic);
            sendSampleEvents(20);
        }
    }
}
