import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class StrategyManager {
    
    private AlpacaClient client;
    private MeanReversionStrategy meanReversion;
    private TrendFollowingStrategy trendFollowing;
    
    private String currentStrategyName = "None";
    
    public StrategyManager(AlpacaClient client) {
        this.client = client;
        // Initialize strategies with defaults
        this.meanReversion = new MeanReversionStrategy(0);
        this.trendFollowing = new TrendFollowingStrategy();
    }
    
    public String evaluate(String symbol, double currentPrice, int positionQty) {
        try {
            // 1. Fetch History (last 20 days for SMA/Volatility)
            String historyJson = client.getMarketHistory(symbol, 20);
            List<Double> closes = parseCloses(historyJson);
            
            if (closes.size() < 20) {
                System.out.println("Not enough history for analysis. Holding.");
                return "HOLD";
            }
            
            // 2. Calculate Indicators
            double sma20 = calculateSMA(closes);
            double volatility = calculateVolatility(closes, sma20);
            
            // 3. Regime Detection
            // Simple logic: High Volatility/Trend -> Trend Following. Low Volatility -> Mean Reversion.
            // Let's use a threshold. If stdDev > 2% of price, it's volatile.
            double volatilityPct = volatility / currentPrice;
            
            String decision = "HOLD";
            
            if (volatilityPct > 0.015) { // > 1.5% volatility
                currentStrategyName = "Trend Following";
                trendFollowing.setMovingAverage(sma20);
                decision = trendFollowing.evaluateWithSMA(symbol, currentPrice, positionQty, sma20);
            } else {
                currentStrategyName = "Mean Reversion";
                meanReversion.setTargetPrice(sma20);
                decision = meanReversion.evaluate(symbol, currentPrice, positionQty);
            }
            
            System.out.println("Regime: Volatility=" + String.format("%.2f%%", volatilityPct * 100) + 
                             " -> Strategy: " + currentStrategyName);
            
            return decision;
            
        } catch (Exception e) {
            e.printStackTrace();
            return "HOLD";
        }
    }

    // Overloaded method for Backtesting (injects history directly)
    public String evaluateBacktest(String symbol, double currentPrice, int positionQty, List<Double> history) {
        if (history.size() < 20) {
            return "HOLD";
        }
        
        // 2. Calculate Indicators
        double sma20 = calculateSMA(history);
        double volatility = calculateVolatility(history, sma20);
        
        // 3. Regime Detection
        double volatilityPct = volatility / currentPrice;
        
        String decision = "HOLD";
        
        if (volatilityPct > 0.015) { // > 1.5% volatility
            currentStrategyName = "Trend Following";
            trendFollowing.setMovingAverage(sma20);
            decision = trendFollowing.evaluateWithSMA(symbol, currentPrice, positionQty, sma20);
        } else {
            currentStrategyName = "Mean Reversion";
            meanReversion.setTargetPrice(sma20);
            decision = meanReversion.evaluate(symbol, currentPrice, positionQty);
        }
        
        // Optional: Print less verbose logs during backtest
        // System.out.println("Backtest: " + symbol + " | Vol=" + String.format("%.2f%%", volatilityPct * 100) + " | " + decision);
        
        return decision;
    }
    
    private double calculateSMA(List<Double> prices) {
        double sum = 0;
        for (Double p : prices) sum += p;
        return sum / prices.size();
    }
    
    private double calculateVolatility(List<Double> prices, double mean) {
        double sumSqDiff = 0;
        for (Double p : prices) {
            sumSqDiff += Math.pow(p - mean, 2);
        }
        return Math.sqrt(sumSqDiff / prices.size());
    }
    
    private List<Double> parseCloses(String json) {
        List<Double> prices = new ArrayList<>();
        // Regex to find "c":123.45
        Pattern pattern = Pattern.compile("\"c\":\\s*([0-9.]+)");
        Matcher matcher = pattern.matcher(json);
        while (matcher.find()) {
            prices.add(Double.parseDouble(matcher.group(1)));
        }
        return prices;
    }
}
