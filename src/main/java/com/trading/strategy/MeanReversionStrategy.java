package com.trading.strategy;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Mean Reversion strategy - buys when price is below average, sells when above.
 */
public final class MeanReversionStrategy implements TradingStrategy {
    private static final Logger logger = LoggerFactory.getLogger(MeanReversionStrategy.class);
    private static final double THRESHOLD = 0.02; // 2% threshold
    
    private double targetPrice;

    public MeanReversionStrategy(double targetPrice) {
        this.targetPrice = targetPrice;
    }

    public void setTargetPrice(double targetPrice) {
        this.targetPrice = targetPrice;
        logger.debug("Updated target price to {}", targetPrice);
    }

    @Override
    public TradingSignal evaluate(String symbol, double currentPrice, int positionQty) {
        var diff = (currentPrice - targetPrice) / targetPrice;
        
        logger.debug("Analyzing {}: Current=${}, Target=${}, Pos={}, Diff={}%", 
            symbol, currentPrice, targetPrice, positionQty, diff * 100);

        if (diff < -THRESHOLD && positionQty == 0) {
            var reason = String.format("Price %.2f%% below target", diff * 100);
            logger.info("{}: BUY signal - {}", symbol, reason);
            return new TradingSignal.Buy(reason);
        } else if (diff > THRESHOLD && positionQty > 0) {
            var reason = String.format("Price %.2f%% above target", diff * 100);
            logger.info("{}: SELL signal - {}", symbol, reason);
            return new TradingSignal.Sell(reason);
        }
        
        return new TradingSignal.Hold("Within threshold");
    }
}
