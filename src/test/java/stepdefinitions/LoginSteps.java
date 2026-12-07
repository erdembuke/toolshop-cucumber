package stepdefinitions;

import static org.assertj.core.api.Assertions.assertThat;

import api.models.User;
import core.config.ConfigReader;
import core.context.ContextKey;
import core.context.ScenarioContext;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import pages.LoginPage;
import testdata.UserData;

public class LoginSteps {

    private final LoginPage loginPage;
    private final ScenarioContext context;

    public LoginSteps(LoginPage loginPage, ScenarioContext context) {
        this.loginPage = loginPage;
        this.context = context;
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
        loginPage.loginAs(currentUser().email(), UserData.WRONG_PASSWORD);
    }

    @When("the customer logs in")
    public void theCustomerLogsIn() {
        loginPage.loginAs(currentUser().email(), currentUser().password());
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

    private User currentUser() {
        return context.get(ContextKey.CURRENT_USER, User.class);
    }


}
