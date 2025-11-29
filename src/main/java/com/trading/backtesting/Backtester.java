package com.trading.backtesting;

import com.trading.strategy.StrategyManager;
import com.trading.strategy.TradingSignal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Backtesting engine for simulating strategy performance.
 */
public final class Backtester {
    private static final Logger logger = LoggerFactory.getLogger(Backtester.class);
    private static final int DAYS = 100;
    private static final double START_PRICE = 400.0;
    private static final double INITIAL_CAPITAL = 10000.0;

    public static void main(String[] args) {
        logger.info("Starting Backtest Simulation for SPY...");

        var prices = generateMockData(DAYS, START_PRICE);
        var strategyManager = new StrategyManager(null);

        double cash = INITIAL_CAPITAL;
        int shares = 0;

        System.out.println("Day\tPrice\tAction\tShares\tCash\tValue");
        System.out.println("-----------------------------------------------------");

        // Start from day 20 to have enough history
        for (int i = 20; i < prices.size(); i++) {
            var currentPrice = prices.get(i);
            var history = prices.subList(i - 20, i);

            var signal = strategyManager.evaluateWithHistory("SPY", currentPrice, shares, history);

            switch (signal) {
                case TradingSignal.Buy b -> {
                    int qtyToBuy = (int) (cash / currentPrice);
                    if (qtyToBuy > 0) {
                        shares += qtyToBuy;
                        cash -= qtyToBuy * currentPrice;
                        System.out.printf("%d\t%.2f\tBUY\t%d\t%.2f\t%.2f\n",
                            i, currentPrice, shares, cash, cash + shares * currentPrice);
                    }
                }
                case TradingSignal.Sell s -> {
                    if (shares > 0) {
                        cash += shares * currentPrice;
                        shares = 0;
                        System.out.printf("%d\t%.2f\tSELL\t%d\t%.2f\t%.2f\n",
                            i, currentPrice, shares, cash, cash + shares * currentPrice);
                    }
                }
                case TradingSignal.Hold h -> {
                    // No action
                }
            }
        }

        var finalValue = cash + (shares * prices.get(prices.size() - 1));
        var returnPct = ((finalValue - INITIAL_CAPITAL) / INITIAL_CAPITAL) * 100;

        System.out.println("-----------------------------------------------------");
        System.out.printf("Final Portfolio Value: $%.2f\n", finalValue);
        System.out.printf("Return: %.2f%%\n", returnPct);

        logger.info("Backtest completed: Final Value=${}, Return={}%",
            String.format("%.2f", finalValue), String.format("%.2f", returnPct));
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
