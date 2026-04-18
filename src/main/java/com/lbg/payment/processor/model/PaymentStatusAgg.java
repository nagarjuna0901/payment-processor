package com.lbg.payment.processor.model;

import java.math.BigDecimal;

public interface PaymentStatusAgg {
    String getStatus();
    Long getTotalCount();
    BigDecimal getTotalAmount();
}
