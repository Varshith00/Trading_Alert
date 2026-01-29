package com.tradealert.providers;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tradealert.utils.PriceProviderException;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

@Component
public class YFinancePriceProvider implements PriceProvider {

    private static final Logger logger = LoggerFactory.getLogger(YFinancePriceProvider.class);
    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper;

    public YFinancePriceProvider() {
        this.httpClient = new OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build();
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public double getPrice(String symbol) {
        Double price = fetchFromYahoo(symbol);
        if (price == null) {
            price = fetchFromStooq(symbol);
        }
        if (price == null) {
            throw new PriceProviderException("No price available for " + symbol);
        }
        return price;
    }

    private Double fetchFromYahoo(String symbol) {
        String url = "https://query1.finance.yahoo.com/v7/finance/quote?symbols=" + symbol;
        Request request = new Request.Builder()
            .url(url)
            .addHeader("User-Agent", "Mozilla/5.0")
            .build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                logger.warn("Yahoo price fetch non-200: symbol={}, status={}", symbol, response.code());
                return null;
            }

            String body = response.body().string();
            JsonNode root = objectMapper.readTree(body);
            JsonNode result = root.path("quoteResponse").path("result");

            if (!result.isArray() || result.isEmpty()) {
                logger.warn("Yahoo empty quote result: symbol={}", symbol);
                return null;
            }

            JsonNode quote = result.get(0);
            JsonNode priceNode = quote.path("regularMarketPrice");
            if (priceNode.isMissingNode()) {
                priceNode = quote.path("regularMarketPreviousClose");
            }

            return priceNode.isMissingNode() ? null : priceNode.asDouble();
        } catch (IOException e) {
            logger.warn("Yahoo fetch error: symbol={}, error={}", symbol, e.getMessage());
            return null;
        }
    }

    private Double fetchFromStooq(String symbol) {
        String url = String.format(
            "https://stooq.pl/q/l/?s=%s.us&f=sd2t2ohlcv&h&e=csv",
            symbol.toLowerCase()
        );
        Request request = new Request.Builder().url(url).build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                logger.warn("Stooq price fetch failed: symbol={}, status={}", symbol, response.code());
                return null;
            }

            String body = response.body().string().trim();
            if (body.isEmpty()) {
                return null;
            }

            String[] lines = body.split("\n");
            if (lines.length < 2) {
                return null;
            }

            String[] values = lines[1].split(",");
            if (values.length < 5) {
                return null;
            }

            // Close price is typically at index 4
            return Double.parseDouble(values[4]);
        } catch (Exception e) {
            logger.warn("Stooq fetch error: symbol={}, error={}", symbol, e.getMessage());
            return null;
        }
    }
}
