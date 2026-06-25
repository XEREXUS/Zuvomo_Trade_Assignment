package com.tradingsignaltracker.trading.binance;

import com.tradingsignaltracker.trading.exception.BadRequestException;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.math.BigDecimal;

@Component
public class RestClientBinancePriceClient implements BinancePriceClient {

    private final RestClient restClient;

    public RestClientBinancePriceClient(RestClient binanceRestClient) {
        this.restClient = binanceRestClient;
    }

    @Override
    public BigDecimal getCurrentPrice(String symbol) {
        try {
            BinanceTickerResponse response = restClient.get()
                    .uri(uriBuilder -> uriBuilder.path("/api/v3/ticker/price")
                            .queryParam("symbol", symbol)
                            .build())
                    .retrieve()
                    .body(BinanceTickerResponse.class);

            if (response == null || response.price() == null) {
                throw new BadRequestException("Unable to fetch Binance price for symbol " + symbol);
            }
            return new BigDecimal(response.price());
        } catch (NumberFormatException | RestClientException ex) {
            throw new BadRequestException("Unable to fetch Binance price for symbol " + symbol);
        }
    }
}
