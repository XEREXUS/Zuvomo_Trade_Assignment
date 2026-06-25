package com.tradingsignaltracker.trading.service;

import com.tradingsignaltracker.trading.domain.Direction;
import com.tradingsignaltracker.trading.domain.SignalStatus;
import com.tradingsignaltracker.trading.domain.TradingSignal;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.Instant;

@Service
public class SignalEvaluationService {

    private static final BigDecimal ONE_HUNDRED = new BigDecimal("100");

    private final Clock clock;

    public SignalEvaluationService(Clock clock) {
        this.clock = clock;
    }

    public EvaluationResult evaluate(TradingSignal signal, BigDecimal currentPrice) {
        if (signal.getStatus().isFinal()) {
            return new EvaluationResult(signal.getStatus(), signal.getRealizedRoi(), false);
        }

        SignalStatus newStatus = nextStatus(signal, currentPrice);
        BigDecimal roi = calculateRoi(signal, currentPrice);
        boolean changed = newStatus != signal.getStatus()
                || signal.getRealizedRoi() == null
                || signal.getRealizedRoi().compareTo(roi) != 0;

        return new EvaluationResult(newStatus, roi, changed);
    }

    public BigDecimal calculateRoi(TradingSignal signal, BigDecimal currentPrice) {
        BigDecimal delta = signal.getDirection() == Direction.BUY
                ? currentPrice.subtract(signal.getEntryPrice())
                : signal.getEntryPrice().subtract(currentPrice);

        return delta.divide(signal.getEntryPrice(), 6, RoundingMode.HALF_UP)
                .multiply(ONE_HUNDRED)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private SignalStatus nextStatus(TradingSignal signal, BigDecimal currentPrice) {
        if (signal.getDirection() == Direction.BUY) {
            if (currentPrice.compareTo(signal.getTargetPrice()) >= 0) {
                return SignalStatus.TARGET_HIT;
            }
            if (currentPrice.compareTo(signal.getStopLoss()) <= 0) {
                return SignalStatus.STOPLOSS_HIT;
            }
        } else {
            if (currentPrice.compareTo(signal.getTargetPrice()) <= 0) {
                return SignalStatus.TARGET_HIT;
            }
            if (currentPrice.compareTo(signal.getStopLoss()) >= 0) {
                return SignalStatus.STOPLOSS_HIT;
            }
        }

        if (Instant.now(clock).isAfter(signal.getExpiryTime())) {
            return SignalStatus.EXPIRED;
        }
        return SignalStatus.OPEN;
    }

    public record EvaluationResult(SignalStatus status, BigDecimal realizedRoi, boolean changed) {
    }
}
