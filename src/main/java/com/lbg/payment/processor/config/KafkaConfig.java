package com.lbg.payment.processor.config;

import com.lbg.payment.processor.dto.PaymentEvent;
import com.lbg.payment.processor.event.FinalFailureEvent;
import com.lbg.payment.processor.exception.ValidationException;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.common.TopicPartition;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.util.backoff.FixedBackOff;

@Configuration
@RequiredArgsConstructor
public class KafkaConfig {

    private final ApplicationEventPublisher eventPublisher;

    @Value("${payment.processor.concurrency:3}")
    private int concurrency;

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, PaymentEvent>
    batchKafkaListenerContainerFactory(
            ConsumerFactory<String, PaymentEvent> consumerFactory,
            DefaultErrorHandler errorHandler
    ) {
        ConcurrentKafkaListenerContainerFactory<String, PaymentEvent> factory =
                new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory);
        factory.setBatchListener(true);
        factory.setConcurrency(concurrency);
        factory.setCommonErrorHandler(errorHandler);

        return factory;
    }

    // 🔹 Error Handler (Retry + DLQ + Business Hook)
    @Bean
    public DefaultErrorHandler errorHandler(KafkaTemplate<String, Object> kafkaTemplate) {
        DeadLetterPublishingRecoverer recoverer =
                new DeadLetterPublishingRecoverer(
                        kafkaTemplate,
                        (record, throwable) -> {
                            PaymentEvent event = (PaymentEvent) record.value();

                            // publish an application event instead of invoking the service directly
                            eventPublisher.publishEvent(new FinalFailureEvent(event, throwable));

                            return new TopicPartition("payments.submitted.dlq", record.partition());
                        }
                );

        // Retry 3 times with backoff
        FixedBackOff backOff = new FixedBackOff(1000L, 3);

        DefaultErrorHandler handler = new DefaultErrorHandler(recoverer, backOff);

        // Validation failures should not be retried - handle them immediately
        handler.addNotRetryableExceptions(ValidationException.class);

        return handler;
    }
}
