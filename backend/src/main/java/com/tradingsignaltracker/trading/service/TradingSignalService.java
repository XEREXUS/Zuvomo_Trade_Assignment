package com.tradingsignaltracker.trading.service;

import com.tradingsignaltracker.trading.binance.BinancePriceClient;
import com.tradingsignaltracker.trading.domain.SignalStatus;
import com.tradingsignaltracker.trading.domain.TradingSignal;
import com.tradingsignaltracker.trading.dto.CreateSignalRequest;
import com.tradingsignaltracker.trading.dto.SignalResponse;
import com.tradingsignaltracker.trading.dto.SignalStatusResponse;
import com.tradingsignaltracker.trading.exception.NotFoundException;
import com.tradingsignaltracker.trading.repository.TradingSignalRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class TradingSignalService {

    private final TradingSignalRepository repository;
    private final BinancePriceClient priceClient;
    private final SignalValidationService validationService;
    private final SignalEvaluationService evaluationService;
    private final SignalMapper mapper;

    public TradingSignalService(
            TradingSignalRepository repository,
            BinancePriceClient priceClient,
            SignalValidationService validationService,
            SignalEvaluationService evaluationService,
            SignalMapper mapper
    ) {
        this.repository = repository;
        this.priceClient = priceClient;
        this.validationService = validationService;
        this.evaluationService = evaluationService;
        this.mapper = mapper;
    }

    @Transactional
    public SignalResponse create(CreateSignalRequest request) {
        validationService.validate(request);
        TradingSignal signal = new TradingSignal();
        signal.setSymbol(request.symbol().trim().toUpperCase());
        signal.setDirection(request.direction());
        signal.setEntryPrice(request.entryPrice());
        signal.setStopLoss(request.stopLoss());
        signal.setTargetPrice(request.targetPrice());
        signal.setEntryTime(request.entryTime());
        signal.setExpiryTime(request.expiryTime());
        signal.setStatus(SignalStatus.OPEN);

        return mapper.toResponse(repository.save(signal));
    }

    @Transactional
    public List<SignalResponse> getAll() {
        return repository.findAll()
                .stream()
                .map(this::refreshIfPossible)
                .map(mapper::toResponse)
                .toList();
    }

    @Transactional
    public SignalResponse getById(Long id) {
        return mapper.toResponse(refreshIfPossible(findById(id)));
    }

    @Transactional
    public SignalStatusResponse getStatus(Long id) {
        TradingSignal signal = refreshIfPossible(findById(id));
        BigDecimal currentPrice = signal.getStatus().isFinal()
                ? null
                : priceClient.getCurrentPrice(signal.getSymbol());
        return new SignalStatusResponse(
                signal.getId(),
                signal.getSymbol(),
                signal.getStatus(),
                signal.getRealizedRoi(),
                currentPrice
        );
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new NotFoundException("Signal " + id + " not found");
        }
        repository.deleteById(id);
    }

    @Transactional
    public void evaluateOpenSignals() {
        repository.findByStatus(SignalStatus.OPEN).forEach(this::refreshIfPossible);
    }

    private TradingSignal refreshIfPossible(TradingSignal signal) {
        if (signal.getStatus().isFinal()) {
            return signal;
        }
        BigDecimal currentPrice = priceClient.getCurrentPrice(signal.getSymbol());
        SignalEvaluationService.EvaluationResult result = evaluationService.evaluate(signal, currentPrice);
        if (result.changed()) {
            signal.setStatus(result.status());
            signal.setRealizedRoi(result.realizedRoi());
            return repository.save(signal);
        }
        return signal;
    }

    private TradingSignal findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException("Signal " + id + " not found"));
    }
}
