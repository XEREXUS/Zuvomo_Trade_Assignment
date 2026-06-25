package com.tradingsignaltracker.trading.dto;

import com.tradingsignaltracker.trading.domain.SignalStatus;

import java.math.BigDecimal;

public record SignalStatusResponse(
        Long id,
        String symbol,
        SignalStatus status,
        BigDecimal realizedRoi,
        BigDecimal currentPrice
) {
}
