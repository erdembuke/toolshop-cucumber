package core.driver;

import core.config.ConfigReader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.openqa.selenium.WebDriver;

/**
 * Holds one WebDriver per thread, so parallel scenarios never share a browser
 * The browser is created on first use, so scenarios that never touch the UI never open one.
 */
public final class DriverManager {

    private static final Logger LOG = LoggerFactory.getLogger(DriverManager.class);
    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private DriverManager() {
    }

    public static WebDriver getDriver() {
        if (!hasDriver()) {
            String browser = ConfigReader.get("browser");
            boolean headless = ConfigReader.getBoolean("headless");
            LOG.info("Starting {} (headless={})", browser, headless);
            DRIVER.set(DriverFactory.createDriver(browser, headless, ConfigReader.get("browser.language")));
        }
        return DRIVER.get();
    }

    /** True if this thread already has a browser. Unlike getDriver(), never opens one */
    public static boolean hasDriver() {
        return DRIVER.get() != null;
    }

    public static void quitDriver() {
        WebDriver driver = DRIVER.get();
        if (driver != null) {
            try {
                LOG.info("Quitting browser");
                DRIVER.get().quit();
            } finally {
                DRIVER.remove();
            }
        }
    }

}
