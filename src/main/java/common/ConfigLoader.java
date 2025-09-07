package common;

import io.vertx.core.json.JsonObject;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class ConfigLoader {

    private static final Logger log = Logger.getLogger(ConfigLoader.class);
    private static JsonObject config;
    private static final String CONFIG_FILE = "application.json";

    private static void loadConfig() {
        if (config == null) {
            try {
                InputStream is = ConfigLoader.class
                        .getClassLoader()
                        .getResourceAsStream(CONFIG_FILE);

                if (is == null) {
                    throw new RuntimeException("Configuration file not found: " + CONFIG_FILE);
                }

                String configContent = new String(is.readAllBytes(), StandardCharsets.UTF_8);
                config = new JsonObject(configContent);

                log.config("Config loaded from " + CONFIG_FILE);

            } catch (Exception e) {
                log.error("Failed to load configuration: " + e.getMessage());
                throw new RuntimeException("Failed to load configuration file: " + CONFIG_FILE, e);
            }
        }
    }

    public static JsonObject getConfig() {
        loadConfig();
        return config;
    }

    public static JsonObject getRabbitMQConfig() {
        loadConfig();
        return config.getJsonObject("rabbitmq");
    }

    public static JsonObject getAppConfig() {
        loadConfig();
        return config.getJsonObject("app");
    }

    public static Object getValue(String path) {
        loadConfig();
        String[] parts = path.split("\\.");
        JsonObject current = config;

        for (int i = 0; i < parts.length - 1; i++) {
            current = current.getJsonObject(parts[i]);
            if (current == null) {
                return null;
            }
        }

        return current.getValue(parts[parts.length - 1]);
    }

    public static String getString(String path) {
        Object value = getValue(path);
        return value != null ? value.toString() : null;
    }

    public static Integer getInteger(String path) {
        Object value = getValue(path);
        return value instanceof Number ? ((Number) value).intValue() : null;
    }

    public static Boolean getBoolean(String path) {
        Object value = getValue(path);
        return value instanceof Boolean ? (Boolean) value : null;
    }

    public static void printConfig() {
        loadConfig();
        log.info("Current Configuration:\n{}", config.encodePrettily());
    }
}