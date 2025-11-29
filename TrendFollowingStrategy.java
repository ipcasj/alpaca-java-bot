import java.util.List;

public class TrendFollowingStrategy implements TradingStrategy {
    
    // Simple Moving Average (SMA) Crossover
    // If Price > SMA(20) -> BUY (Trend is UP)
    // If Price < SMA(20) -> SELL (Trend is DOWN)
    
    @Override
    public String evaluate(String symbol, double currentPrice, int positionQty) {
        // In a real implementation, we would pass historical data to this method.
        // For this demo, we will assume the caller (StrategyManager) provides the SMA or we calculate it here.
        // However, to keep the interface simple, we'll rely on a helper or assume the StrategyManager 
        // has already fetched history and passed relevant context.
        
        // BUT, since the interface is fixed: evaluate(symbol, price, qty), 
        // we need a way to get history. 
        // Option A: Pass AlpacaClient to Strategy constructor.
        // Option B: Change interface.
        // Let's go with Option A for now, or better yet, let StrategyManager handle data fetching 
        // and pass a "Context" object.
        
        // To avoid breaking the interface right now, let's assume we are just checking against a provided SMA.
        // Wait, I can't do that without changing the interface or constructor.
        
        // Let's modify the design slightly: The StrategyManager will calculate indicators and pass them?
        // No, strategies should be self-contained logic.
        
        // Let's add a `setHistory(List<Double> prices)` method or similar if needed.
        // For this MVP, let's inject the history via a setter before calling evaluate, 
        // OR just pass the calculated SMA in the constructor (if it was static, which it isn't).
        
        // SIMPLIFICATION: We will calculate SMA from a list of prices that we store/update.
        // For this specific file, I'll add a method `updateHistory(List<Double> history)` 
        // but since I can't change the interface easily in one go without breaking other things,
        // I'll stick to the plan: StrategyManager does the heavy lifting of data and passes it?
        
        // Actually, let's just make the StrategyManager calculate the SMA and pass it? 
        // No, that leaks logic.
        
        // Let's add a `setMovingAverage(double sma)` method to this class.
        return "HOLD"; // Placeholder, logic will be in the overloaded evaluate or using a field.
    }
    
    private double movingAverage = 0;
    
    public void setMovingAverage(double sma) {
        this.movingAverage = sma;
    }
    
    public String evaluateWithSMA(String symbol, double currentPrice, int positionQty, double sma) {
        System.out.println("Trend Strategy: Price=" + currentPrice + ", SMA=" + sma);
        
        if (currentPrice > sma * 1.01) { // 1% buffer above SMA
            if (positionQty == 0) return "BUY";
        } else if (currentPrice < sma * 0.99) { // 1% buffer below SMA
            if (positionQty > 0) return "SELL";
        }
        
        return "HOLD";
    }
}
