import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Backtester {

    public static void main(String[] args) {
        System.out.println("Starting Backtest Simulation for SPY...");
        
        // 1. Generate Mock Historical Data (Random Walk with Trend)
        // In a real app, we would load this from a CSV or API
        List<Double> prices = generateMockData(100, 400.0); // 100 days, start at $400
        
        // 2. Setup Simulation
        double cash = 10000.0; // Start with $10k
        int shares = 0;
        double portfolioValue = cash;
        
        // We need a dummy client for StrategyManager constructor (it won't be used in backtest method)
        StrategyManager strategyManager = new StrategyManager(null);
        
        System.out.println("Day\tPrice\tAction\tShares\tCash\tValue");
        System.out.println("-----------------------------------------------------");

        // 3. Run Simulation Loop
        // Start from day 20 to have enough history for indicators
        for (int i = 20; i < prices.size(); i++) {
            double currentPrice = prices.get(i);
            
            // Slice history for the last 20 days relative to 'i'
            List<Double> historyWindow = prices.subList(i - 20, i);
            
            String action = strategyManager.evaluateBacktest("SPY", currentPrice, shares, historyWindow);
            
            if ("BUY".equals(action)) {
                // Buy as much as possible
                int qtyToBuy = (int) (cash / currentPrice);
                if (qtyToBuy > 0) {
                    shares += qtyToBuy;
                    cash -= qtyToBuy * currentPrice;
                    System.out.printf("%d\t%.2f\tBUY\t%d\t%.2f\t%.2f\n", i, currentPrice, shares, cash, (cash + shares * currentPrice));
                }
            } else if ("SELL".equals(action)) {
                // Sell all
                if (shares > 0) {
                    cash += shares * currentPrice;
                    shares = 0;
                    System.out.printf("%d\t%.2f\tSELL\t%d\t%.2f\t%.2f\n", i, currentPrice, shares, cash, (cash + shares * currentPrice));
                }
            }
            
            // Update Portfolio Value
            portfolioValue = cash + (shares * currentPrice);
        }
        
        System.out.println("-----------------------------------------------------");
        System.out.printf("Final Portfolio Value: $%.2f\n", portfolioValue);
        System.out.printf("Return: %.2f%%\n", ((portfolioValue - 10000.0) / 10000.0) * 100);
    }
    
    private static List<Double> generateMockData(int days, double startPrice) {
        List<Double> data = new ArrayList<>();
        double price = startPrice;
        Random rand = new Random(12345); // Fixed seed for reproducibility
        
        for (int i = 0; i < days; i++) {
            data.add(price);
            // Random daily change between -2% and +2.1% (slight upward bias)
            double change = (rand.nextDouble() * 0.041) - 0.02; 
            price = price * (1.0 + change);
        }
        return data;
    }
}
