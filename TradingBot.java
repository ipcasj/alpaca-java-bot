import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TradingBot {
    
    private static final String SYMBOL = "SPY";
    private static final int QTY = 1;
    // Hardcoded target price for demo purposes (approximate AAPL price)
    // In production, this would be dynamic.
    private static final double TARGET_PRICE = 230.00; 

    public static void main(String[] args) {
        System.out.println("Starting Java Trading Bot...");
        
        Config config = new Config();
        if (!config.isValid()) {
            System.err.println("Error: API Keys not found!");
            System.err.println("Please set APCA_API_KEY_ID and APCA_API_SECRET_KEY environment variables.");
            System.exit(1);
        }
        
        AlpacaClient client = new AlpacaClient(config);
        StrategyManager strategyManager = new StrategyManager(client);
        
        try {
            // Check connection
            String account = client.getAccount();
            System.out.println("Connected to Alpaca! Account Status: " + extractJsonValue(account, "status"));
            
            // Main Loop
            while (true) {
                try {
                    // 1. Get Market Data
                    String barJson = client.getLatestBar(SYMBOL);
                    double currentPrice = parsePrice(barJson);
                    
                    if (currentPrice <= 0) {
                        System.out.println("Error fetching price, skipping...");
                        continue;
                    }

                    // 2. Get Position
                    String positionJson = client.getPosition(SYMBOL);
                    int qty = 0;
                    if (positionJson != null) {
                        qty = Integer.parseInt(extractJsonValue(positionJson, "qty"));
                    }

                    // 3. Evaluate Strategy via Manager
                    String action = strategyManager.evaluate(SYMBOL, currentPrice, qty);
                    
                    // 4. Execute Trade
                    if ("BUY".equals(action)) {
                        System.out.println("SIGNAL: BUY " + SYMBOL);
                        String order = client.placeOrder(SYMBOL, QTY, "buy", "market", "day");
                        System.out.println("Order Placed: " + extractJsonValue(order, "id"));
                    } else if ("SELL".equals(action)) {
                        System.out.println("SIGNAL: SELL " + SYMBOL);
                        String order = client.placeOrder(SYMBOL, QTY, "sell", "market", "day");
                        System.out.println("Order Placed: " + extractJsonValue(order, "id"));
                    } else {
                        System.out.println("SIGNAL: HOLD");
                    }

                } catch (Exception e) {
                    System.err.println("Error in loop: " + e.getMessage());
                    e.printStackTrace();
                }
                
                // Sleep for 10 seconds
                System.out.println("Waiting 10 seconds...");
                Thread.sleep(10000);
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    // Quick and dirty JSON parser for specific fields to avoid dependencies
    private static String extractJsonValue(String json, String key) {
        if (json == null) return "";
        Pattern pattern = Pattern.compile("\"" + key + "\":\\s*\"?([^,\"}]+)\"?");
        Matcher matcher = pattern.matcher(json);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return "";
    }
    
    private static double parsePrice(String json) {
        // Look for "c":123.45 inside the JSON
        // The structure for latest bar is usually {"bar":{"c":235.5,...}} or similar depending on feed
        Pattern pattern = Pattern.compile("\"c\":\\s*([0-9.]+)");
        Matcher matcher = pattern.matcher(json);
        if (matcher.find()) {
            return Double.parseDouble(matcher.group(1));
        }
        return 0.0;
    }
}
