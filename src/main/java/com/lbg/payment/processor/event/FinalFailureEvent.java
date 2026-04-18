package com.lbg.payment.processor.event;

import com.lbg.payment.processor.dto.PaymentEvent;

/**
 * Event published when a message is moved to DLQ / final failure happens in the consumer error handler.
 */
public record FinalFailureEvent(PaymentEvent event, Throwable cause) {

}

