package stepdefinitions;

import static org.assertj.core.api.Assertions.assertThat;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import pages.HomePage;

public class HomeSteps {

    private final HomePage homePage;

    public HomeSteps(HomePage homePage) {
        this.homePage = homePage;
    }

    @When("the user opens the home page")
    public void theUserOpensTheHomePage() {
        homePage.open();
    }

    @Then("the page title should contain {string}")
    public void thePageTitleShouldContain(String expectedText) {
        assertThat(homePage.getTitle()).contains(expectedText);
    }
}
