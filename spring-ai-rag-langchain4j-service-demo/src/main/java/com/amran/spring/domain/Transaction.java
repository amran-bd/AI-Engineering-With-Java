package com.amran.spring.domain;

import java.math.BigDecimal;
import java.time.Instant;

public record Transaction(String customerId, BigDecimal amount, String currency,
                          String country, String deviceId, Instant timestamp) {}
