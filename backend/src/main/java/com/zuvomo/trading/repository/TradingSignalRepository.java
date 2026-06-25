package com.zuvomo.trading.repository;

import com.zuvomo.trading.domain.SignalStatus;
import com.zuvomo.trading.domain.TradingSignal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TradingSignalRepository extends JpaRepository<TradingSignal, Long> {

    List<TradingSignal> findByStatus(SignalStatus status);
}
