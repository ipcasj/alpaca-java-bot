public class MeanReversionStrategy implements TradingStrategy {
    
    // Simple logic: 
    // If price drops 5% below average -> BUY
    // If price rises 5% above average -> SELL
    // For this demo, we'll use a hardcoded "target" price since we don't have historical data storage yet.
    // In a real app, this would calculate Moving Average from historical bars.
    
    private double targetPrice;

    public MeanReversionStrategy(double targetPrice) {
        this.targetPrice = targetPrice;
    }
    
    public void setTargetPrice(double targetPrice) {
        this.targetPrice = targetPrice;
    }

    @Override
    public String evaluate(String symbol, double currentPrice, int positionQty) {
        System.out.println("Analyzing " + symbol + ": Current=" + currentPrice + ", Target=" + targetPrice + ", Pos=" + positionQty);
        
        double diff = (currentPrice - targetPrice) / targetPrice;

        if (diff < -0.02) { // Price is 2% below target
            if (positionQty == 0) {
                return "BUY";
            }
        } else if (diff > 0.02) { // Price is 2% above target
            if (positionQty > 0) {
                return "SELL";
            }
        }
        
        return "HOLD";
    }
}
