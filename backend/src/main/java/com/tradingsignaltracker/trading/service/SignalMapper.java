package com.tradingsignaltracker.trading.service;

import com.tradingsignaltracker.trading.domain.TradingSignal;
import com.tradingsignaltracker.trading.dto.SignalResponse;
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
