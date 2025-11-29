package com.trading.backtesting;

import com.trading.metrics.PerformanceMetrics;
import com.trading.strategy.StrategyManager;
import com.trading.strategy.TradingSignal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Professional backtesting engine with comprehensive performance metrics.
 */
public final class Backtester {
    private static final Logger logger = LoggerFactory.getLogger(Backtester.class);
    private static final int DAYS = 100;
    private static final double START_PRICE = 400.0;
    private static final double INITIAL_CAPITAL = 10000.0;

    public static void main(String[] args) {
        logger.info("Starting Professional Backtest with Performance Metrics...");

        var prices = generateMockData(DAYS, START_PRICE);
        var strategyManager = new StrategyManager(null);
        var metrics = new PerformanceMetrics(INITIAL_CAPITAL);

        double cash = INITIAL_CAPITAL;
        int shares = 0;
        LocalDateTime currentDate = LocalDateTime.now().minusDays(DAYS);

        System.out.println("\n" + "=".repeat(70));
        System.out.println("                    BACKTEST SIMULATION");
        System.out.println("=".repeat(70));
        System.out.println("\nDay\tDate\t\tPrice\tAction\tShares\tCash\t\tValue");
        System.out.println("-".repeat(90));

        // Start from day 20 to have enough history
        for (int i = 20; i < prices.size(); i++) {
            var currentPrice = prices.get(i);
            var history = prices.subList(i - 20, i);
            currentDate = currentDate.plusDays(1);

            var signal = strategyManager.evaluateWithHistory("SPY", currentPrice, shares, history);

            switch (signal) {
                case TradingSignal.Buy b -> {
                    int qtyToBuy = (int) (cash / currentPrice);
                    if (qtyToBuy > 0) {
                        shares += qtyToBuy;
                        cash -= qtyToBuy * currentPrice;
                        
                        // Record trade (no P&L yet on entry)
                        var trade = new PerformanceMetrics.Trade(
                            currentDate, "SPY", "BUY", qtyToBuy, currentPrice, 0.0
                        );
                        
                        System.out.printf("%d\t%s\t%.2f\tBUY\t%d\t$%.2f\t$%.2f\n",
                            i, currentDate.toLocalDate(), currentPrice, shares, 
                            cash, cash + shares * currentPrice);
                    }
                }
                case TradingSignal.Sell s -> {
                    if (shares > 0) {
                        var exitValue = shares * currentPrice;
                        var profitLoss = exitValue - (INITIAL_CAPITAL - cash);
                        cash += exitValue;
                        
                        // Record trade with P&L
                        var trade = new PerformanceMetrics.Trade(
                            currentDate, "SPY", "SELL", shares, currentPrice, profitLoss
                        );
                        metrics.recordTrade(trade);
                        
                        shares = 0;
                        
                        System.out.printf("%d\t%s\t%.2f\tSELL\t%d\t$%.2f\t$%.2f (P&L: $%.2f)\n",
                            i, currentDate.toLocalDate(), currentPrice, shares, 
                            cash, cash, profitLoss);
                    }
                }
                case TradingSignal.Hold h -> {
                    // No action
                }
            }
        }

        // Close any open position at end
        if (shares > 0) {
            var finalPrice = prices.get(prices.size() - 1);
            var exitValue = shares * finalPrice;
            var profitLoss = exitValue - (INITIAL_CAPITAL - cash);
            cash += exitValue;
            
            var trade = new PerformanceMetrics.Trade(
                currentDate, "SPY", "SELL (CLOSE)", shares, finalPrice, profitLoss
            );
            metrics.recordTrade(trade);
            
            logger.info("Closed final position: {} shares at ${}", shares, finalPrice);
            shares = 0;
        }

        System.out.println("-".repeat(90));
        System.out.printf("\nFinal Cash Position: $%.2f\n", cash);

        // Display Professional Performance Dashboard
        metrics.printDashboard();

        logger.info("Backtest completed successfully");
    }

    private static List<Double> generateMockData(int days, double startPrice) {
        var data = new ArrayList<Double>();
        var price = startPrice;
        var rand = new Random(12345);

        for (int i = 0; i < days; i++) {
            data.add(price);
            var change = (rand.nextDouble() * 0.041) - 0.02;
            price = price * (1.0 + change);
        }

        return data;
    }
}
