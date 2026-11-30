package stepdefinitions;

import core.driver.DriverManager;
import io.cucumber.java.After;

/**
 * Runs around every scenario. No @Before is needed: DriverManager opens the browser on first use
 */
public class Hooks {

    @After
    public void quitBrowser() {
        DriverManager.quitDriver();
    }
}
