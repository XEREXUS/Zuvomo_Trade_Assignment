package com.zuvomo.trading.binance;

import java.math.BigDecimal;

public interface BinancePriceClient {

    BigDecimal getCurrentPrice(String symbol);
}
