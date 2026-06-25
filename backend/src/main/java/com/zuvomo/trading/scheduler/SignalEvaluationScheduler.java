package com.zuvomo.trading.scheduler;

import com.zuvomo.trading.service.TradingSignalService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class SignalEvaluationScheduler {

    private final TradingSignalService service;

    public SignalEvaluationScheduler(TradingSignalService service) {
        this.service = service;
    }

    @Scheduled(fixedDelayString = "${app.signal-evaluation-delay-ms}")
    public void evaluateOpenSignals() {
        service.evaluateOpenSignals();
    }
}
