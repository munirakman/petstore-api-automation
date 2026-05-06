package config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class Config {

    private static final Logger log = LoggerFactory.getLogger(Config.class);
    private static final String CONFIG_FILE = "config.properties";
    private static final Properties properties = new Properties();

    static {
        loadProperties();
    }

    private Config() {
        // Utility class
    }

    private static void loadProperties() {
        try (InputStream input = Config.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (input == null) {
                throw new RuntimeException("Unable to find " + CONFIG_FILE);
            }
            properties.load(input);
            log.info("Configuration loaded successfully from {}", CONFIG_FILE);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load configuration: " + e.getMessage(), e);
        }
    }

    public static String getBaseUrl() {
        return get("base.url");
    }

    public static int getConnectionTimeout() {
        return Integer.parseInt(get("connection.timeout"));
    }

    public static int getReadTimeout() {
        return Integer.parseInt(get("read.timeout"));
    }

    public static String getLogLevel() {
        return get("log.level");
    }

    public static String get(String key) {
        String value = properties.getProperty(key);
        if (value == null) {
            throw new RuntimeException("Configuration key not found: " + key);
        }
        return value.trim();
    }
}
