package com.tradingsignaltracker.trading.service;

import com.tradingsignaltracker.trading.binance.BinancePriceClient;
import com.tradingsignaltracker.trading.domain.Direction;
import com.tradingsignaltracker.trading.domain.SignalStatus;
import com.tradingsignaltracker.trading.domain.TradingSignal;
import com.tradingsignaltracker.trading.repository.TradingSignalRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TradingSignalServiceTest {

    private final Instant now = Instant.parse("2026-06-23T10:00:00Z");

    @Mock
    private TradingSignalRepository repository;

    @Mock
    private BinancePriceClient priceClient;

    @Test
    void getByIdRefreshesOpenSignalAndPersistsStatus() {
        TradingSignal signal = signal();
        when(repository.findById(1L)).thenReturn(Optional.of(signal));
        when(priceClient.getCurrentPrice("BTCUSDT")).thenReturn(new BigDecimal("121"));
        when(repository.save(signal)).thenReturn(signal);

        TradingSignalService service = service();

        assertThat(service.getById(1L).status()).isEqualTo(SignalStatus.TARGET_HIT);
        verify(repository).save(signal);
    }

    @Test
    void getByIdDoesNotRefetchFinalSignal() {
        TradingSignal signal = signal();
        signal.setStatus(SignalStatus.EXPIRED);
        signal.setRealizedRoi(new BigDecimal("-1.00"));
        when(repository.findById(1L)).thenReturn(Optional.of(signal));

        TradingSignalService service = service();

        assertThat(service.getById(1L).status()).isEqualTo(SignalStatus.EXPIRED);
        verify(priceClient, never()).getCurrentPrice(any());
    }

    private TradingSignalService service() {
        Clock clock = Clock.fixed(now, ZoneOffset.UTC);
        return new TradingSignalService(
                repository,
                priceClient,
                new SignalValidationService(clock),
                new SignalEvaluationService(clock),
                new SignalMapper()
        );
    }

    private TradingSignal signal() {
        TradingSignal signal = new TradingSignal();
        signal.setSymbol("BTCUSDT");
        signal.setDirection(Direction.BUY);
        signal.setEntryPrice(new BigDecimal("100"));
        signal.setStopLoss(new BigDecimal("90"));
        signal.setTargetPrice(new BigDecimal("120"));
        signal.setEntryTime(now.minusSeconds(60));
        signal.setExpiryTime(now.plusSeconds(3600));
        signal.setStatus(SignalStatus.OPEN);
        return signal;
    }
}
