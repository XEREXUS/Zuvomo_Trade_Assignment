package com.zuvomo.trading.service;

import com.zuvomo.trading.domain.TradingSignal;
import com.zuvomo.trading.dto.SignalResponse;
import org.springframework.stereotype.Component;

@Component
public class SignalMapper {

    public SignalResponse toResponse(TradingSignal signal) {
        return new SignalResponse(
                signal.getId(),
                signal.getSymbol(),
                signal.getDirection(),
                signal.getEntryPrice(),
                signal.getStopLoss(),
                signal.getTargetPrice(),
                signal.getEntryTime(),
                signal.getExpiryTime(),
                signal.getCreatedAt(),
                signal.getStatus(),
                signal.getRealizedRoi()
        );
    }
}
