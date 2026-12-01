package stepdefinitions;

import static org.assertj.core.api.Assertions.assertThat;

import core.config.ConfigReader;
import core.driver.DriverManager;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import pages.HomePage;

public class HomeSteps {

    private final HomePage homePage = new HomePage();

    @When("the user opens the home page")
    public void theUserOpensTheHomePage() {
        homePage.open();
    }

    @Then("the page title should contain {string}")
    public void thePageTitleShouldContain(String expectedText) {
        assertThat(homePage.getTitle()).contains(expectedText);
    }
}
