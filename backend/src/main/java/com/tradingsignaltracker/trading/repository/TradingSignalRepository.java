package com.tradingsignaltracker.trading.repository;

import com.tradingsignaltracker.trading.domain.SignalStatus;
import com.tradingsignaltracker.trading.domain.TradingSignal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TradingSignalRepository extends JpaRepository<TradingSignal, Long> {

    List<TradingSignal> findByStatus(SignalStatus status);
}
