import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class AlpacaClient {
    private final Config config;
    private final HttpClient httpClient;

    public AlpacaClient(Config config) {
        this.config = config;
        this.httpClient = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_2)
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    public String getAccount() throws Exception {
        return sendRequest("/v2/account", "GET", null);
    }

    public String getClock() throws Exception {
        return sendRequest("/v2/clock", "GET", null);
    }
    
    public String getPosition(String symbol) throws Exception {
         try {
            return sendRequest("/v2/positions/" + symbol, "GET", null);
        } catch (Exception e) {
            // 404 means no position
            if (e.getMessage().contains("404")) {
                return null;
            }
            throw e;
        }
    }

    public String placeOrder(String symbol, int qty, String side, String type, String timeInForce) throws Exception {
        String jsonBody = String.format(
            "{\"symbol\": \"%s\", \"qty\": %d, \"side\": \"%s\", \"type\": \"%s\", \"time_in_force\": \"%s\"}",
            symbol, qty, side, type, timeInForce
        );
        return sendRequest("/v2/orders", "POST", jsonBody);
    }
    
    // Helper for getting latest bar (simplified for demo, usually requires Market Data API URL)
    // Note: Alpaca Market Data API is at a different URL (data.alpaca.markets)
    public String getLatestBar(String symbol) throws Exception {
        // Using the IEX data feed (free)
        String dataUrl = "https://data.alpaca.markets/v2/stocks/" + symbol + "/bars/latest?feed=iex";
        
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(dataUrl))
                .header("APCA-API-KEY-ID", config.getApiKey())
                .header("APCA-API-SECRET-KEY", config.getApiSecret())
                .header("Content-Type", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() >= 200 && response.statusCode() < 300) {
            return response.body();
        } else {
            throw new RuntimeException("API Request failed: " + response.statusCode() + " - " + response.body());
        }
    }

    public String getMarketHistory(String symbol, int limit) throws Exception {
        // Fetch historical bars (1Day timeframe)
        String dataUrl = "https://data.alpaca.markets/v2/stocks/" + symbol + "/bars?timeframe=1Day&limit=" + limit + "&feed=iex";
        
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(dataUrl))
                .header("APCA-API-KEY-ID", config.getApiKey())
                .header("APCA-API-SECRET-KEY", config.getApiSecret())
                .header("Content-Type", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() >= 200 && response.statusCode() < 300) {
            return response.body();
        } else {
            throw new RuntimeException("API Request failed: " + response.statusCode() + " - " + response.body());
        }
    }

    private String sendRequest(String endpoint, String method, String jsonBody) throws Exception {
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(config.getBaseUrl() + endpoint))
                .header("APCA-API-KEY-ID", config.getApiKey())
                .header("APCA-API-SECRET-KEY", config.getApiSecret())
                .header("Content-Type", "application/json");

        if ("POST".equalsIgnoreCase(method)) {
            builder.POST(HttpRequest.BodyPublishers.ofString(jsonBody));
        } else {
            builder.GET();
        }

        HttpRequest request = builder.build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() >= 200 && response.statusCode() < 300) {
            return response.body();
        } else {
            throw new RuntimeException("API Request failed: " + response.statusCode() + " - " + response.body());
        }
    }
}
