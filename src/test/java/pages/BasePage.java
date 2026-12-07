package pages;

import core.config.ConfigReader;
import core.driver.DriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.List;

/**
 * Common base for all page objects. Pages expose business actions;
 * locators stay private inside each page, assertions stay in the steps
 * Every interaction waits for its element first, so pages never need sleeps
 */
public abstract class BasePage {

    protected static final By HEADING = dataTest("page-title");
    private final Logger log = LoggerFactory.getLogger(getClass());
    private final WebDriver driver;
    private final WebDriverWait wait;

    protected BasePage() {
        this.driver = DriverManager.getDriver();
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getInt("timeout.seconds")));
    }

    public String getTitle() {
        return driver.getTitle();
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    /**
     * The page's main heading, e.g. "My account". Not the browser tab title (see getTitle).
     */
    public String getHeading() {
        return getText(HEADING);
    }

    /**
     * Locator for the site's test attributes: dataTest("email") finds [data-test='email'].
     */
    protected static By dataTest(String value) {
        return By.cssSelector("[data-test='" + value + "']");
    }

    protected void openPath(String path) {
        driver.get(ConfigReader.get("base.url") + path);
    }

    protected void click(By locator) {
        log.debug("Clicking {}", locator);
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
    }

    /**
     * Never logs the text itself: it may be a password
     */
    protected void type(By locator, String text) {
        log.debug("Typing into {}", locator);
        WebElement element = waitForVisible(locator);
        element.clear();
        element.sendKeys(text);
    }

    protected void selectByVisibleText(By locator, String visibleText) {
        log.debug("Selecting '{}' in {}", visibleText, locator);
        new Select(waitForVisible(locator)).selectByVisibleText(visibleText);
    }

    protected void selectByValue(By locator, String value) {
        log.debug("Selecting value '{}' in {}", value, locator);
        new Select(waitForVisible(locator)).selectByValue(value);
    }

    protected String getText(By locator) {
        return waitForVisible(locator).getText();
    }

    /**
     * Waits until at least one matching element is visible, then returns the texts of all of them.
     */
    protected List<String> getTexts(By locator) {
        return wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locator))
                .stream()
                .map(WebElement::getText)
                .toList();
    }

    /**
     * Checks the page as it is right now, without waiting
     */
    protected boolean isDisplayed(By locator) {
        List<WebElement> elements = driver.findElements(locator);
        return !elements.isEmpty() && elements.get(0).isDisplayed();
    }

    /**
     * Waits for a navigation or redirect to finish, e.g. waitForUrlContaining("/auth/login").
     */
    protected void waitForUrlContaining(String fragment) {
        wait.until(ExpectedConditions.urlContains(fragment));
    }

    protected WebElement waitForVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }


}
