package com.trading.strategy;

import com.trading.api.AlpacaClient;
import com.trading.api.model.Bar;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Manages dynamic strategy switching based on market regime detection.
 */
public final class StrategyManager {
    private static final Logger logger = LoggerFactory.getLogger(StrategyManager.class);
    private static final double VOLATILITY_THRESHOLD = 0.015; // 1.5%
    
    private final AlpacaClient client;
    private final MeanReversionStrategy meanReversion;
    private final TrendFollowingStrategy trendFollowing;
    private String currentRegime = "Unknown";

    public StrategyManager(AlpacaClient client) {
        this.client = client;
        this.meanReversion = new MeanReversionStrategy(0);
        this.trendFollowing = new TrendFollowingStrategy();
    }

    public TradingSignal evaluate(String symbol, double currentPrice, int positionQty) {
        try {
            var bars = client.getMarketHistory(symbol, 20);
            var closes = bars.stream().map(Bar::close).toList();
            
            if (closes.size() < 20) {
                logger.warn("Insufficient history: {} bars (need 20)", closes.size());
                return new TradingSignal.Hold("Insufficient history");
            }
            
            return evaluateWithHistory(symbol, currentPrice, positionQty, closes);
            
        } catch (Exception e) {
            logger.error("Error evaluating strategy", e);
            return new TradingSignal.Hold("Error: " + e.getMessage());
        }
    }

    public TradingSignal evaluateWithHistory(String symbol, double currentPrice, int positionQty, List<Double> history) {
        var sma = calculateSMA(history);
        var volatility = calculateVolatility(history, sma);
        var volatilityPct = volatility / currentPrice;

        // Regime Detection
        TradingSignal signal;
        if (volatilityPct > VOLATILITY_THRESHOLD) {
            currentRegime = "Trend Following";
            trendFollowing.setMovingAverage(sma);
            signal = trendFollowing.evaluate(symbol, currentPrice, positionQty);
        } else {
            currentRegime = "Mean Reversion";
            meanReversion.setTargetPrice(sma);
            signal = meanReversion.evaluate(symbol, currentPrice, positionQty);
        }

        logger.info("Regime: {} (Vol={}%) -> Signal: {}", 
            currentRegime, String.format("%.2f", volatilityPct * 100), signal.toAction());

        return signal;
    }

    private double calculateSMA(List<Double> prices) {
        return prices.stream()
                .mapToDouble(Double::doubleValue)
                .average()
                .orElse(0.0);
    }

    private double calculateVolatility(List<Double> prices, double mean) {
        var sumSqDiff = prices.stream()
                .mapToDouble(p -> Math.pow(p - mean, 2))
                .sum();
        return Math.sqrt(sumSqDiff / prices.size());
    }

    public String getCurrentRegime() {
        return currentRegime;
    }
}
