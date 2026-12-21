package com.minibank.kafka;

import java.math.BigDecimal;

public record TransferEvent(
        String eventId,
        Long fromAccountId,
        Long toAccountId,
        BigDecimal amount
) {
}