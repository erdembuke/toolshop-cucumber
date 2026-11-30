package stepdefinitions;

import static org.assertj.core.api.Assertions.assertThat;

import core.config.ConfigReader;
import core.driver.DriverManager;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

public class HomeSteps {

    @When("the user opens the home page")
    public void theUserOpensTheHomePage() {
        DriverManager.getDriver().get(ConfigReader.get("base.url"));
    }

    @Then("the page title should contain {string}")
    public void thePageTitleShouldContain(String expectedText) {
        assertThat(DriverManager.getDriver().getTitle()).contains(expectedText);
    }
}
