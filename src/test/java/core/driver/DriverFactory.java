package core.driver;

import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.util.Locale;

/**
 * Creates WebDriver instances. Knows HOW to build a browser; does not store it (see DriverManager)
 */
public final class DriverFactory {

    private static final Dimension HEADLESS_WINDOW_SIZE = new Dimension(1920, 1080);
    private static final String CHROMIUM_HEADLESS_ARG = "--headless";
    private static final String FIREFOX_HEADLESS_ARG = "-headless";

    private DriverFactory() {
    }

    public static WebDriver createDriver(String browser, boolean headless) {
        WebDriver driver = switch (browser.toLowerCase(Locale.ROOT)) {
            case "chrome" -> createChrome(headless);
            case "firefox" -> createFirefox(headless);
            case "edge" -> createEdge(headless);
            default -> throw new IllegalArgumentException(
                    "Unsupported browser '" + browser + "'. Use chrome, firefox or edge.");
        };
        if (headless) {
            driver.manage().window().setSize(HEADLESS_WINDOW_SIZE);
        } else {
            driver.manage().window().maximize();
        }
        return driver;
    }

    private static WebDriver createChrome(boolean headless) {
        ChromeOptions options = new ChromeOptions();
        if (headless) {
            options.addArguments(CHROMIUM_HEADLESS_ARG);
        }
        return new ChromeDriver(options);
    }

    private static WebDriver createFirefox(boolean headless) {
        FirefoxOptions options = new FirefoxOptions();
        if (headless) {
            options.addArguments(FIREFOX_HEADLESS_ARG);
        }
        return new FirefoxDriver(options);
    }

    private static WebDriver createEdge(boolean headless) {
        EdgeOptions options = new EdgeOptions();
        if (headless) {
            options.addArguments(CHROMIUM_HEADLESS_ARG);
        }
        return new EdgeDriver(options);
    }


}
