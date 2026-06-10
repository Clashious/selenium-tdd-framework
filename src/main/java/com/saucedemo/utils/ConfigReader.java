package com.saucedemo.utils;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * ConfigReader - Reads key-value pairs from config.properties
 *
 * WHY THIS CLASS EXISTS:
 *   - Avoids hardcoding URLs, credentials, timeouts in test code
 *   - Change environment (dev/staging/prod) by editing ONE file
 *   - Tests remain unchanged when config values change
 *
 * HOW IT WORKS:
 *   - Java's Properties class reads .properties files
 *   - We load the file ONCE using a static block (class-level)
 *   - getProperty("key") returns the value for that key
 *
 * USAGE IN TESTS:
 *   ConfigReader.getProperty("base.url")     → "https://www.saucedemo.com"
 *   ConfigReader.getProperty("browser")      → "chrome"
 *   ConfigReader.getProperty("implicit.wait") → "10"
 */
public class ConfigReader {

    // ─── Static Properties Object ──────────────────────────────────
    // 'static' means ONE instance shared across all classes
    // 'final' means it cannot be reassigned
    private static final Properties properties = new Properties();

    // ─── Config File Path ──────────────────────────────────────────
    // Path relative to project root (where Maven runs from)
    private static final String CONFIG_FILE_PATH =
        "src/main/resources/config.properties";

    // ─── Static Initializer Block ──────────────────────────────────
    // Runs ONCE when the class is first loaded by JVM
    // Loads the properties file into memory
    static {
        loadProperties();
    }

    // ─── Private Constructor ───────────────────────────────────────
    // Prevents instantiation — this is a utility class
    // Usage: ConfigReader.getProperty("key") — no 'new' needed
    private ConfigReader() {
        throw new IllegalStateException(
            "ConfigReader is a utility class — do not instantiate"
        );
    }

    // ─── Load Properties ───────────────────────────────────────────

    /**
     * Loads the config.properties file into the Properties object.
     *
     * TWO STRATEGIES (tries both):
     *   1. FileInputStream  → loads from file system path
     *                         works when running from Eclipse/Maven
     *   2. ClassLoader      → loads from classpath
     *                         works in packaged JAR scenarios
     */
    private static void loadProperties() {
        // Strategy 1: Load from file system
        try (FileInputStream fis = new FileInputStream(CONFIG_FILE_PATH)) {
            properties.load(fis);
            System.out.println(
                "[ConfigReader] Loaded config from: " + CONFIG_FILE_PATH
            );
            return; // success — no need for strategy 2
        } catch (IOException e) {
            System.out.println(
                "[ConfigReader] File system load failed, trying classpath..."
            );
        }

        // Strategy 2: Load from classpath (fallback)
        try (InputStream is = ConfigReader.class
                .getClassLoader()
                .getResourceAsStream("config.properties")) {

            if (is != null) {
                properties.load(is);
                System.out.println(
                    "[ConfigReader] Loaded config from classpath"
                );
            } else {
                throw new RuntimeException(
                    "[ConfigReader] FATAL: config.properties not found!\n" +
                    "Expected at: " + CONFIG_FILE_PATH
                );
            }
        } catch (IOException e) {
            throw new RuntimeException(
                "[ConfigReader] FATAL: Failed to load config.properties\n" +
                "Error: " + e.getMessage()
            );
        }
    }

    // ─── Public API ────────────────────────────────────────────────

    /**
     * Returns the value for a given property key.
     *
     * @param key - the property key e.g. "base.url"
     * @return the property value as String
     * @throws RuntimeException if key not found
     *
     * Example:
     *   ConfigReader.getProperty("base.url")
     *   → "https://www.saucedemo.com"
     */
    public static String getProperty(String key) {
        String value = properties.getProperty(key);

        if (value == null || value.trim().isEmpty()) {
            throw new RuntimeException(
                "[ConfigReader] Key not found in config.properties: '" + key + "'\n" +
                "Available keys: " + properties.stringPropertyNames()
            );
        }

        return value.trim();
    }

    /**
     * Returns an integer value for a given key.
     * Used for timeout values like "implicit.wait" = "10"
     *
     * @param key - the property key
     * @return integer value
     * @throws RuntimeException if value cannot be parsed as int
     */
    public static int getIntProperty(String key) {
        String value = getProperty(key);
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new RuntimeException(
                "[ConfigReader] Value for key '" + key +
                "' is not a valid integer: '" + value + "'"
            );
        }
    }

    /**
     * Returns a boolean value for a given key.
     * Used for feature flags e.g. "headless=true"
     *
     * @param key - the property key
     * @return boolean value (true if value equals "true" ignoring case)
     */
    public static boolean getBooleanProperty(String key) {
        return Boolean.parseBoolean(getProperty(key));
    }

    /**
     * Returns value or a default if key is missing.
     * Safer version that won't throw for optional config keys.
     *
     * @param key          - the property key
     * @param defaultValue - fallback if key is absent
     * @return property value or defaultValue
     */
    public static String getPropertyOrDefault(String key, String defaultValue) {
        String value = properties.getProperty(key);
        if (value == null || value.trim().isEmpty()) {
            System.out.println(
                "[ConfigReader] Key '" + key +
                "' not found, using default: '" + defaultValue + "'"
            );
            return defaultValue;
        }
        return value.trim();
    }
}