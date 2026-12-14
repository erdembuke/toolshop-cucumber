package stepdefinitions;

import core.config.ConfigReader;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import pages.LoginPage;
import state.UserState;
import testdata.UserData;

import static org.assertj.core.api.Assertions.assertThat;

public class LoginSteps {

    private final LoginPage loginPage;
    private final UserState userState;

    public LoginSteps(LoginPage loginPage, UserState userState) {
        this.loginPage = loginPage;
        this.userState = userState;
    }

    @Given("the user is on the login page")
    public void theUserIsOnTheLoginPage() {
        loginPage.open();
    }

    @When("the user logs in with an unregistered email")
    public void theUserLogsInWithAnUnregisteredEmail() {
        loginPage.loginAs(UserData.uniqueEmail(), UserData.WRONG_PASSWORD);
    }

    @When("the customer logs in with a wrong password")
    public void theCustomerLogsInWithWrongPassword() {
        loginPage.loginAs(userState.getCurrentUser().email(), UserData.WRONG_PASSWORD);
    }

    @When("the customer logs in")
    public void theCustomerLogsIn() {
        loginPage.loginAs(userState.getCurrentUser().email(),
                          userState.getCurrentUser().password());
    }

    @When("the admin logs in")
    public void theAdminLogsIn() {
        loginPage.loginAs(ConfigReader.get("admin.email"), ConfigReader.get("admin.password"));
    }

    @When("the user logs in with email {string} and password {string}")
    public void theUserLogsInWithEmailAndPassword(String email, String password) {
        loginPage.loginAs(email, password);
    }

    @Then("the login page should be displayed")
    public void theLoginPageShouldBeDisplayed() {
        loginPage.waitUntilOpen();
        assertThat(loginPage.getCurrentUrl()).endsWith("/auth/login");
    }

    @Then("the {word} field error should be {string}")
    public void theFieldErrorShouldBe(String field, String expectedMessage) {
        assertThat(loginPage.getFieldError(field)).isEqualTo(expectedMessage);
    }

    @Then("the login error should be {string}")
    public void theLoginErrorShouldBe(String expectedMessage) {
        assertThat(loginPage.getErrorMessage()).isEqualTo(expectedMessage);
    }


}
