package com.trading.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.trading.api.model.Bar;
import com.trading.api.model.Position;
import com.trading.config.Config;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Modern HTTP client for Alpaca Markets API.
 * Uses Jackson for JSON parsing and proper logging.
 */
public final class AlpacaClient {
    private static final Logger logger = LoggerFactory.getLogger(AlpacaClient.class);
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(10);
    
    private final HttpClient httpClient;
    private final Config config;
    private final ObjectMapper objectMapper;

    public AlpacaClient(Config config) {
        this.config = config;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(REQUEST_TIMEOUT)
                .build();
        this.objectMapper = new ObjectMapper()
                .registerModule(new JavaTimeModule());
                
        logger.info("AlpacaClient initialized for {}", config.baseUrl());
    }

    public JsonNode getAccount() throws Exception {
        logger.debug("Fetching account information");
        var response = sendRequest(config.baseUrl() + "/v2/account", "GET");
        return objectMapper.readTree(response);
    }

    public JsonNode getClock() throws Exception {
        var response = sendRequest(config.baseUrl() + "/v2/clock", "GET");
        return objectMapper.readTree(response);
    }

    public Optional<Position> getPosition(String symbol) {
        try {
            logger.debug("Fetching position for {}", symbol);
            var response = sendRequest(config.baseUrl() + "/v2/positions/" + symbol, "GET");
            var position = objectMapper.readValue(response, Position.class);
            return Optional.of(position);
        } catch (Exception e) {
            logger.debug("No position found for {}", symbol);
            return Optional.empty();
        }
    }

    public String placeOrder(String symbol, int qty, String side, String type, String timeInForce) throws Exception {
        logger.info("Placing {} order: {} {} shares", side.toUpperCase(), symbol, qty);
        
        var orderJson = String.format("""
            {
                "symbol": "%s",
                "qty": %d,
                "side": "%s",
                "type": "%s",
                "time_in_force": "%s"
            }
            """, symbol, qty, side, type, timeInForce);
        
        return sendRequest(config.baseUrl() + "/v2/orders", "POST", orderJson);
    }

    public List<Bar> getMarketHistory(String symbol, int limit) throws Exception {
        logger.debug("Fetching {} bars for {}", limit, symbol);
        
        // Request more days back to ensure we get enough trading days (skipping weekends/holidays)
        var start = java.time.ZonedDateTime.now(java.time.ZoneId.of("America/New_York"))
                .minusDays(limit * 2L)
                .format(java.time.format.DateTimeFormatter.ISO_OFFSET_DATE_TIME);
                
        var url = String.format("https://data.alpaca.markets/v2/stocks/%s/bars?timeframe=1Day&feed=iex&limit=%d&start=%s", 
                symbol, limit, java.net.URLEncoder.encode(start, java.nio.charset.StandardCharsets.UTF_8));
        var response = sendRequest(url, "GET");
        var root = objectMapper.readTree(response);
        
        var bars = new ArrayList<Bar>();
        var barsArray = root.get("bars");
        
        if (barsArray != null && barsArray.isArray()) {
            for (var barNode : barsArray) {
                bars.add(objectMapper.treeToValue(barNode, Bar.class));
            }
        }
        
        logger.debug("Retrieved {} bars for {}", bars.size(), symbol);
        return bars;
    }

    public Bar getLatestBar(String symbol) throws Exception {
        var url = String.format("https://data.alpaca.markets/v2/stocks/%s/bars/latest?feed=iex", symbol);
        var response = sendRequest(url, "GET");
        var root = objectMapper.readTree(response);
        var barNode = root.get("bar");
        
        if (barNode == null) {
            throw new IllegalStateException("No bar data found in response");
        }
        
        return objectMapper.treeToValue(barNode, Bar.class);
    }

    private String sendRequest(String url, String method) throws Exception {
        return sendRequest(url, method, null);
    }

    private String sendRequest(String url, String method, String body) throws Exception {
        var builder = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("APCA-API-KEY-ID", config.apiKey())
                .header("APCA-API-SECRET-KEY", config.apiSecret())
                .header("Content-Type", "application/json")
                .timeout(REQUEST_TIMEOUT);

        var request = switch (method.toUpperCase()) {
            case "GET" -> builder.GET().build();
            case "POST" -> builder.POST(HttpRequest.BodyPublishers.ofString(body != null ? body : "{}")).build();
            case "DELETE" -> builder.DELETE().build();
            default -> throw new IllegalArgumentException(String.format("Unsupported HTTP method: %s", method));
        };

        var response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() >= 200 && response.statusCode() < 300) {
            return response.body();
        } else {
            var errorMsg = String.format("API Request failed: %d - %s", response.statusCode(), response.body());
            if (response.statusCode() == 404) {
                logger.debug(errorMsg);
            } else {
                logger.error(errorMsg);
            }
            throw new RuntimeException(errorMsg);
        }
    }
}
