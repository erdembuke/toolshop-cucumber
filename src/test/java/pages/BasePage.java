package pages;

import core.config.ConfigReader;
import core.driver.DriverManager;
import org.openqa.selenium.WebDriver;

/**
 * Common base for all page objects. Pages expose business actions;
 * locators stay private inside each page, assertions stay in the steps
 */
public abstract class BasePage {

    private final WebDriver driver;

    protected BasePage() {
        this.driver = DriverManager.getDriver();
    }

    public String getTitle() {
        return driver.getTitle();
    }

    protected void openPath(String path) {
        driver.get(ConfigReader.get("base.url") + path);
    }

}
