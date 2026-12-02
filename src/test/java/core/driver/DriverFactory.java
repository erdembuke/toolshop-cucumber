package core.driver;

import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.chromium.ChromiumOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import java.util.Locale;
import java.util.Map;

/**
 * Creates WebDriver instances. Knows HOW to build a browser; does not store it (see DriverManager)
 * The browser language is fixed, so the site renders the same texts on every machine
 */
public final class DriverFactory {

    private static final Dimension HEADLESS_WINDOW_SIZE = new Dimension(1920, 1080);
    private static final String CHROMIUM_HEADLESS_ARG = "--headless";
    private static final String FIREFOX_HEADLESS_ARG = "-headless";
    private static final String LANGUAGE_PREF = "intl.accept.languages";

    private DriverFactory() {
    }

    public static WebDriver createDriver(String browser, boolean headless, String language) {
        WebDriver driver = switch (browser.toLowerCase(Locale.ROOT)) {
            case "chrome" -> new ChromeDriver(chromiumOptions(new ChromeOptions(), headless, language));
            case "edge" -> new EdgeDriver(chromiumOptions(new EdgeOptions(), headless, language));
            case "firefox" -> new FirefoxDriver(firefoxOptions(headless, language));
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

    /** Chrome and Edge share the Chromium engine, so they take the same settings
     */
    private static <T extends ChromiumOptions<?>> T chromiumOptions(T options, boolean headless, String language) {
        options.setExperimentalOption("prefs", Map.of(LANGUAGE_PREF, language));
        if (headless) {
            options.addArguments(CHROMIUM_HEADLESS_ARG);
        }
        return options;
    }

    private static FirefoxOptions firefoxOptions(boolean headless, String language) {
        FirefoxOptions options = new FirefoxOptions();
        options.addPreference(LANGUAGE_PREF, language);
        if (headless) {
            options.addArguments(FIREFOX_HEADLESS_ARG);
        }
        return options;
    }


}
