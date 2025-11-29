public interface TradingStrategy {
    /**
     * Evaluate the market and decide whether to trade.
     * @param symbol The symbol to evaluate (e.g., "AAPL")
     * @param currentPrice The current market price
     * @param positionQty Current position quantity (0 if none)
     * @return A decision string: "BUY", "SELL", or "HOLD"
     */
    String evaluate(String symbol, double currentPrice, int positionQty);
}
