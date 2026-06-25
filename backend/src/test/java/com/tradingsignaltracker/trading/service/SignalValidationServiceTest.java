package com.tradingsignaltracker.trading.service;

import com.tradingsignaltracker.trading.domain.Direction;
import com.tradingsignaltracker.trading.dto.CreateSignalRequest;
import com.tradingsignaltracker.trading.exception.BadRequestException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SignalValidationServiceTest {

    private final Instant now = Instant.parse("2026-06-23T10:00:00Z");
    private final SignalValidationService service = new SignalValidationService(
            Clock.fixed(now, ZoneOffset.UTC)
    );

    @Test
    void validatesBuySignalPriceRules() {
        CreateSignalRequest valid = request(Direction.BUY, "100", "90", "120");
        assertThatCode(() -> service.validate(valid)).doesNotThrowAnyException();

        CreateSignalRequest invalidStop = request(Direction.BUY, "100", "100", "120");
        assertThatThrownBy(() -> service.validate(invalidStop))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("BUY stop loss");

        CreateSignalRequest invalidTarget = request(Direction.BUY, "100", "90", "99");
        assertThatThrownBy(() -> service.validate(invalidTarget))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("BUY target");
    }

    @Test
    void validatesSellSignalPriceRules() {
        CreateSignalRequest valid = request(Direction.SELL, "100", "110", "80");
        assertThatCode(() -> service.validate(valid)).doesNotThrowAnyException();

        CreateSignalRequest invalidStop = request(Direction.SELL, "100", "100", "80");
        assertThatThrownBy(() -> service.validate(invalidStop))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("SELL stop loss");

        CreateSignalRequest invalidTarget = request(Direction.SELL, "100", "110", "101");
        assertThatThrownBy(() -> service.validate(invalidTarget))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("SELL target");
    }

    @Test
    void validatesTimeRules() {
        CreateSignalRequest oldEntry = new CreateSignalRequest(
                "BTCUSDT",
                Direction.BUY,
                bd("100"),
                bd("90"),
                bd("120"),
                now.minusSeconds(24 * 60 * 60 + 1),
                now.plusSeconds(60)
        );
        assertThatThrownBy(() -> service.validate(oldEntry))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("24 hours");

        CreateSignalRequest badExpiry = new CreateSignalRequest(
                "BTCUSDT",
                Direction.BUY,
                bd("100"),
                bd("90"),
                bd("120"),
                now,
                now
        );
        assertThatThrownBy(() -> service.validate(badExpiry))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Expiry time");
    }

    private CreateSignalRequest request(Direction direction, String entry, String stop, String target) {
        return new CreateSignalRequest(
                "BTCUSDT",
                direction,
                bd(entry),
                bd(stop),
                bd(target),
                now.minusSeconds(60),
                now.plusSeconds(3600)
        );
    }

    private BigDecimal bd(String value) {
        return new BigDecimal(value);
    }
}
