package com.tradingsignaltracker.trading.dto;

import com.tradingsignaltracker.trading.domain.Direction;
import com.tradingsignaltracker.trading.domain.SignalStatus;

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
