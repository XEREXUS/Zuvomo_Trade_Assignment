package com.zuvomo.trading.dto;

import com.zuvomo.trading.domain.SignalStatus;

import java.math.BigDecimal;

public record SignalStatusResponse(
        Long id,
        String symbol,
        SignalStatus status,
        BigDecimal realizedRoi,
        BigDecimal currentPrice
) {
}
