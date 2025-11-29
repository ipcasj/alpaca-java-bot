package com.trading.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Optional;
import java.util.Properties;

/**
 * Configuration manager for Alpaca API credentials.
 * Loads from environment variables or config.properties file.
 */
public final class Config {
    private static final Logger logger = LoggerFactory.getLogger(Config.class);
    private static final String CONFIG_FILE = "config.properties";
    private static final String DEFAULT_BASE_URL = "https://paper-api.alpaca.markets";
    
    private final String apiKey;
    private final String apiSecret;
    private final String baseUrl;

    public Config() {
        this.baseUrl = loadBaseUrl();
        var credentials = loadCredentials();
        this.apiKey = credentials[0];
        this.apiSecret = credentials[1];
        
        if (isValid()) {
            logger.info("Configuration loaded successfully from {}", 
                apiKey != null && !apiKey.isEmpty() ? "environment/file" : "unknown");
        } else {
            logger.warn("Configuration incomplete - missing API credentials");
        }
    }

    private String[] loadCredentials() {
        // Try environment variables first
        var envKey = System.getenv("APCA_API_KEY_ID");
        var envSecret = System.getenv("APCA_API_SECRET_KEY");
        
        if (envKey != null && envSecret != null) {
            logger.debug("Loaded credentials from environment variables");
            return new String[]{envKey, envSecret};
        }

        // Fall back to properties file
        return loadFromPropertiesFile();
    }

    private String[] loadFromPropertiesFile() {
        try (var fis = new FileInputStream(CONFIG_FILE)) {
            var prop = new Properties();
            prop.load(fis);
            
            var key = prop.getProperty("APCA_API_KEY_ID");
            var secret = prop.getProperty("APCA_API_SECRET_KEY");
            
            if (key != null && secret != null) {
                logger.debug("Loaded credentials from {}", CONFIG_FILE);
                return new String[]{key, secret};
            }
        } catch (IOException e) {
            logger.debug("No config.properties found, credentials must be in environment");
        }
        
        return new String[]{null, null};
    }

    private String loadBaseUrl() {
        return Optional.ofNullable(System.getenv("APCA_API_BASE_URL"))
                .or(() -> {
                    try (var fis = new FileInputStream(CONFIG_FILE)) {
                        var prop = new Properties();
                        prop.load(fis);
                        return Optional.ofNullable(prop.getProperty("APCA_API_BASE_URL"));
                    } catch (IOException e) {
                        return Optional.empty();
                    }
                })
                .orElse(DEFAULT_BASE_URL);
    }

    public String apiKey() {
        return apiKey;
    }

    public String apiSecret() {
        return apiSecret;
    }

    public String baseUrl() {
        return baseUrl;
    }
    
    public boolean isValid() {
        return apiKey != null && !apiKey.isEmpty() && 
               apiSecret != null && !apiSecret.isEmpty();
    }
}
