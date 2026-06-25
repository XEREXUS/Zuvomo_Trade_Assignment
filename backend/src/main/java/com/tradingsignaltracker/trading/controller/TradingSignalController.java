package com.tradingsignaltracker.trading.controller;

import com.tradingsignaltracker.trading.dto.CreateSignalRequest;
import com.tradingsignaltracker.trading.dto.SignalResponse;
import com.tradingsignaltracker.trading.dto.SignalStatusResponse;
import com.tradingsignaltracker.trading.service.TradingSignalService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@CrossOrigin(origins = "${app.cors.allowed-origins}")
@RestController
@RequestMapping("/api/signals")
public class TradingSignalController {

    private final TradingSignalService service;

    public TradingSignalController(TradingSignalService service) {
        this.service = service;
    }

    @Operation(summary = "Create a trading signal")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SignalResponse create(@Valid @RequestBody CreateSignalRequest request) {
        return service.create(request);
    }

    @Operation(summary = "Get all trading signals")
    @GetMapping
    public List<SignalResponse> getAll() {
        return service.getAll();
    }

    @Operation(summary = "Get a trading signal by ID")
    @GetMapping("/{id}")
    public SignalResponse getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @Operation(summary = "Get evaluated status for a trading signal")
    @GetMapping("/{id}/status")
    public SignalStatusResponse getStatus(@PathVariable Long id) {
        return service.getStatus(id);
    }

    @Operation(summary = "Delete a trading signal")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
