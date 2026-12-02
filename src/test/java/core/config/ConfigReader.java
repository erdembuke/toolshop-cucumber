package core.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Properties;

/**
 * Reads framework settings. Lookup order for each key:
 * 1. JVM system property (-Dbrowser=firefox)
 * 2. Environment variable (BROWSER=firefox): upper case, dots replaced by underscores
 * 3. config/config.properties, then the optional config/secrets.properties, on the classpath
 * A missing or invalid value fails fast with a clear message.
 */
public final class ConfigReader {

    private static final String CONFIG_FILE = "config/config.properties";
    private static final String SECRETS_FILE = "config/secrets.properties";
    private static final Properties FILE_PROPERTIES = loadFiles(CONFIG_FILE);

    private ConfigReader() {
    }

    public static String get(String key) {
        String envName = toEnvName(key);
        String value = firstNonBlank(
                System.getProperty(key),
                System.getenv(envName),
                FILE_PROPERTIES.getProperty(key));

        if (value == null) {
            throw new IllegalStateException("Missing config value for '" + key + "'. Set -D"
                    + key + ", environment variable " + envName + ", or add it to " + CONFIG_FILE + " or " + SECRETS_FILE);
        }
        return value.trim();
    }

    public static boolean getBoolean(String key) {
        String value = get(key);
        if (value.equalsIgnoreCase("true")) {
            return true;
        }
        if (value.equalsIgnoreCase("false")) {
            return false;
        }
        throw invalidValue(key, "true or false", value, null);
    }

    public static int getInt(String key) {
        String value = get(key);
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw invalidValue(key, "a whole number", value, e);
        }
    }

    private static Properties loadFiles(String path) {
        Properties properties = new Properties();
        if (!loadInto(properties, CONFIG_FILE)) {
            throw new IllegalStateException("Config file not found on classpath: " + CONFIG_FILE);
        }
        // Optional: on CI the secrets come from environment variables instead
        loadInto(properties, SECRETS_FILE);
        return properties;
    }

    private static boolean loadInto(Properties properties, String path) {
        try (InputStream in = ConfigReader.class.getClassLoader().getResourceAsStream(path)){
            if (in == null) {
                return false;
            }
            properties.load(new InputStreamReader(in, StandardCharsets.UTF_8));
            return true;
        } catch (IOException e) {
            throw new IllegalStateException("Could not read config file: " + path, e);
        }
    }


    private static String firstNonBlank(String... candidates) {
        for (String candidate : candidates) {
            if (!isBlank(candidate)) {
                return candidate;
            }
        }
        return null;
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private static String toEnvName(String key) {
        return key.toUpperCase(Locale.ROOT).replace('.', '_');
    }

    private static IllegalStateException invalidValue(String key, String expected, String value, Throwable cause) {
        return new IllegalStateException("Config '" + key + "' must be " + expected + " but was '" + value + "'", cause);
    }


}
