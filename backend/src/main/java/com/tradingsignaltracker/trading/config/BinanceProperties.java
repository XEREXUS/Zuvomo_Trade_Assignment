package com.tradingsignaltracker.trading.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "binance")
public record BinanceProperties(String baseUrl) {
}
