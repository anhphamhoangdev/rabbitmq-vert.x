package common;

import org.slf4j.LoggerFactory;

public class Logger {
    private final org.slf4j.Logger logger;

    private Logger(String name) {
        this.logger = LoggerFactory.getLogger(name);
    }

    public static Logger getLogger(Class<?> clazz) {
        return new Logger(clazz.getSimpleName());
    }

    public void info(String message) {
        logger.info(message);
    }

    public void info(String format, Object... args) {
        logger.info(format, args);
    }

    public void error(String message) {
        logger.error(message);
    }

    public void error(String format, Object... args) {
        logger.info(format, args);
    }

    public void warn(String message) {
        logger.warn(message);
    }

    public void warn(String format, Object... args) {
        logger.info(format, args);
    }

    public void debug(String message) {
        logger.debug(message);
    }

    // App-specific methods
    public void config(String message) {
        logger.info("📋 {}", message);
    }

    public void success(String message) {
        logger.info("✅ {}", message);
    }

    public void connection(String message) {
        logger.info("🔌 {}", message);
    }

    public void connection(String format, Object... args) {
        logger.info(format, args);
    }
}