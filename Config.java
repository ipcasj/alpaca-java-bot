import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class Config {
    private static final String CONFIG_FILE = "config.properties";
    private String apiKey;
    private String apiSecret;
    private String baseUrl;

    public Config() {
        // Default to Paper Trading URL
        this.baseUrl = "https://paper-api.alpaca.markets";
        loadConfig();
    }

    private void loadConfig() {
        // First try environment variables
        this.apiKey = System.getenv("APCA_API_KEY_ID");
        this.apiSecret = System.getenv("APCA_API_SECRET_KEY");
        
        String envBaseUrl = System.getenv("APCA_API_BASE_URL");
        if (envBaseUrl != null && !envBaseUrl.isEmpty()) {
            this.baseUrl = envBaseUrl;
        }

        // If not in env, try properties file
        if (this.apiKey == null || this.apiSecret == null) {
            try (FileInputStream fis = new FileInputStream(CONFIG_FILE)) {
                Properties prop = new Properties();
                prop.load(fis);
                
                if (this.apiKey == null) this.apiKey = prop.getProperty("APCA_API_KEY_ID");
                if (this.apiSecret == null) this.apiSecret = prop.getProperty("APCA_API_SECRET_KEY");
                if (envBaseUrl == null && prop.getProperty("APCA_API_BASE_URL") != null) {
                    this.baseUrl = prop.getProperty("APCA_API_BASE_URL");
                }
            } catch (IOException e) {
                // Ignore if file doesn't exist, we might rely on Env Vars
                System.out.println("Notice: No config.properties found, relying on Environment Variables.");
            }
        }
    }

    public String getApiKey() {
        return apiKey;
    }

    public String getApiSecret() {
        return apiSecret;
    }

    public String getBaseUrl() {
        return baseUrl;
    }
    
    public boolean isValid() {
        return apiKey != null && !apiKey.isEmpty() && apiSecret != null && !apiSecret.isEmpty();
    }
}
