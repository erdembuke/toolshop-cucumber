package core.driver;

import core.config.ConfigReader;
import org.openqa.selenium.WebDriver;

/**
 * Holds one WebDriver per thread, so parallel scenarios never share a browser
 * The browser is created on first use, so scenarios that never touch the UI never open one.
 */
public final class DriverManager {

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private DriverManager() {

    }

    public static WebDriver getDriver() {
        if (DRIVER.get() == null) {
            DRIVER.set(DriverFactory.createDriver(
                    ConfigReader.get("browser"),
                    ConfigReader.getBoolean("headless")
            ));
        }
        return DRIVER.get();
    }

    public static void quitDriver() {
        WebDriver driver = DRIVER.get();
        if (driver != null) {
            try {
                driver.quit();
            } finally {
                DRIVER.remove();
            }
        }
    }

}
