package com.javatraining.weekone.wallet.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record TransactionLogResponse(
        Long id,
        String type,
        BigDecimal amount,
        BigDecimal balanceAfter,
        OffsetDateTime occurredAt,
        String reference
) {}
