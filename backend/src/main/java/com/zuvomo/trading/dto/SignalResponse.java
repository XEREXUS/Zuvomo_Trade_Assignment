package com.zuvomo.trading.dto;

import com.zuvomo.trading.domain.Direction;
import com.zuvomo.trading.domain.SignalStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record SignalResponse(
        Long id,
        String symbol,
        Direction direction,
        BigDecimal entryPrice,
        BigDecimal stopLoss,
        BigDecimal targetPrice,
        Instant entryTime,
        Instant expiryTime,
        Instant createdAt,
        SignalStatus status,
        BigDecimal realizedRoi
) {
}
