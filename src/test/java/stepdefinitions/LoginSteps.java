package stepdefinitions;

import static org.assertj.core.api.Assertions.assertThat;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import pages.LoginPage;
import testdata.UserData;

public class LoginSteps {

    private final LoginPage loginPage;

    public LoginSteps(LoginPage loginPage) {
        this.loginPage = loginPage;
    }

    @Given("the user is on the login page")
    public void theUserIsOnTheLoginPage() {
        loginPage.open();
    }

    @When("the user logs in with an unregistered email")
    public void theUserLogsInWithAnUnregisteredEmail() {
        loginPage.loginAs(UserData.uniqueEmail(), UserData.WRONG_PASSWORD);
    }

    @Then("the login error should be {string}")
    public void theLoginErrorShouldBe(String expectedMessage) {
        assertThat(loginPage.getErrorMessage()).isEqualTo(expectedMessage);
    }


}
