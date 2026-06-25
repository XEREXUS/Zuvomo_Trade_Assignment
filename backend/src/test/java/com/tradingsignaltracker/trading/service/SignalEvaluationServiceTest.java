package com.tradingsignaltracker.trading.service;

import com.tradingsignaltracker.trading.domain.Direction;
import com.tradingsignaltracker.trading.domain.SignalStatus;
import com.tradingsignaltracker.trading.domain.TradingSignal;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;

class SignalEvaluationServiceTest {

    private final Instant now = Instant.parse("2026-06-23T10:00:00Z");
    private final SignalEvaluationService service = new SignalEvaluationService(
            Clock.fixed(now, ZoneOffset.UTC)
    );

    @Test
    void buySignalHitsTargetAndStopLoss() {
        assertThat(service.evaluate(signal(Direction.BUY), bd("121")).status())
                .isEqualTo(SignalStatus.TARGET_HIT);
        assertThat(service.evaluate(signal(Direction.BUY), bd("89")).status())
                .isEqualTo(SignalStatus.STOPLOSS_HIT);
    }

    @Test
    void sellSignalHitsTargetAndStopLoss() {
        assertThat(service.evaluate(signal(Direction.SELL), bd("79")).status())
                .isEqualTo(SignalStatus.TARGET_HIT);
        assertThat(service.evaluate(signal(Direction.SELL), bd("111")).status())
                .isEqualTo(SignalStatus.STOPLOSS_HIT);
    }

    @Test
    void openSignalExpiresAfterExpiryTime() {
        TradingSignal signal = signal(Direction.BUY);
        signal.setExpiryTime(now.minusSeconds(1));

        assertThat(service.evaluate(signal, bd("100")).status())
                .isEqualTo(SignalStatus.EXPIRED);
    }

    @Test
    void finalSignalsNeverTransitionAgain() {
        TradingSignal signal = signal(Direction.BUY);
        signal.setStatus(SignalStatus.TARGET_HIT);
        signal.setRealizedRoi(bd("20.00"));

        SignalEvaluationService.EvaluationResult result = service.evaluate(signal, bd("50"));

        assertThat(result.status()).isEqualTo(SignalStatus.TARGET_HIT);
        assertThat(result.realizedRoi()).isEqualByComparingTo("20.00");
        assertThat(result.changed()).isFalse();
    }

    @Test
    void calculatesBuyAndSellRoiWithTwoDecimals() {
        assertThat(service.calculateRoi(signal(Direction.BUY), bd("112.345")))
                .isEqualByComparingTo("12.35");
        assertThat(service.calculateRoi(signal(Direction.SELL), bd("87.655")))
                .isEqualByComparingTo("12.35");
    }

    private TradingSignal signal(Direction direction) {
        TradingSignal signal = new TradingSignal();
        signal.setSymbol("BTCUSDT");
        signal.setDirection(direction);
        signal.setEntryPrice(bd("100"));
        if (direction == Direction.BUY) {
            signal.setStopLoss(bd("90"));
            signal.setTargetPrice(bd("120"));
        } else {
            signal.setStopLoss(bd("110"));
            signal.setTargetPrice(bd("80"));
        }
        signal.setEntryTime(now.minusSeconds(60));
        signal.setExpiryTime(now.plusSeconds(3600));
        signal.setStatus(SignalStatus.OPEN);
        return signal;
    }

    private BigDecimal bd(String value) {
        return new BigDecimal(value);
    }
}
