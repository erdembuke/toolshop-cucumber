package stepdefinitions;

import core.driver.DriverManager;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Runs around every scenario. No @Before is needed: DriverManager opens the browser on first use
 */
public class Hooks {

    private static final Logger LOG = LoggerFactory.getLogger(Hooks.class);

    @Before
    public void logStart(Scenario scenario) {
        LOG.info("Starting scenario '{}' {}", scenario.getName(), scenario.getSourceTagNames());
    }

    @After
    public void tearDown(Scenario scenario) {
        try {
            if (scenario.isFailed() && DriverManager.hasDriver()) {
                attachScreenshot(scenario);
            }
        } finally {
            DriverManager.quitDriver();
            LOG.info("Finished scenario '{}': {}", scenario.getName(), scenario.getStatus());
        }
    }

    /** Allure picks up Cucumber attachments, so the screenshot shows in the report */
    private void attachScreenshot(Scenario scenario) {
        byte[] screenshot = ((TakesScreenshot) DriverManager.getDriver()).getScreenshotAs(OutputType.BYTES);
        scenario.attach(screenshot, "image/png", "Screenshot on failure");
    }
}
