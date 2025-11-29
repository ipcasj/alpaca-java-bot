package com.trading.bot;

import com.trading.api.AlpacaClient;
import com.trading.config.Config;
import com.trading.strategy.StrategyManager;
import com.trading.strategy.TradingSignal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;

/**
 * Main trading bot application with hybrid strategy system.
 */
public final class TradingBot {
    private static final Logger logger = LoggerFactory.getLogger(TradingBot.class);
    private static final String SYMBOL = "SPY";
    private static final int QTY = 1;
    private static final Duration SLEEP_DURATION = Duration.ofSeconds(10);

    public static void main(String[] args) {
        logger.info("Starting Java Trading Bot (Modern Edition)...");

        var config = new Config();
        if (!config.isValid()) {
            logger.error("Invalid configuration - missing API credentials");
            System.exit(1);
        }

        var client = new AlpacaClient(config);
        var strategyManager = new StrategyManager(client);

        try {
            // Verify connection
            var account = client.getAccount();
            var status = account.get("status").asText();
            logger.info("Connected to Alpaca! Account Status: {}", status);

            // Main trading loop
            while (true) {
                try {
                    runTradingCycle(client, strategyManager);
                    Thread.sleep(SLEEP_DURATION);
                } catch (InterruptedException e) {
                    logger.info("Bot interrupted, shutting down");
                    Thread.currentThread().interrupt();
                    break;
                } catch (Exception e) {
                    logger.error("Error in trading cycle", e);
                    Thread.sleep(SLEEP_DURATION);
                }
            }
        } catch (Exception e) {
            logger.error("Fatal error", e);
            System.exit(1);
        }
    }

    private static void runTradingCycle(AlpacaClient client, StrategyManager strategyManager) throws Exception {
        // Get current price
        var bar = client.getLatestBar(SYMBOL);
        var currentPrice = bar.close();

        // Get current position
        var position = client.getPosition(SYMBOL);
        var qty = position.map(p -> p.quantity()).orElse(0);

        // Evaluate strategy
        var signal = strategyManager.evaluate(SYMBOL, currentPrice, qty);

        // Execute trade based on signal
        switch (signal) {
            case TradingSignal.Buy buy -> {
                logger.info("SIGNAL: BUY {} - {}", SYMBOL, buy.reason());
                var order = client.placeOrder(SYMBOL, QTY, "buy", "market", "day");
                logger.info("Order placed successfully");
            }
            case TradingSignal.Sell sell -> {
                logger.info("SIGNAL: SELL {} - {}", SYMBOL, sell.reason());
                var order = client.placeOrder(SYMBOL, QTY, "sell", "market", "day");
                logger.info("Order placed successfully");
            }
            case TradingSignal.Hold hold -> {
                logger.debug("SIGNAL: HOLD - {}", hold.reason());
            }
        }
    }
}
