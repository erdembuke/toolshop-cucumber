package stepdefinitions;

import static org.assertj.core.api.Assertions.assertThat;

import api.UserApi;
import api.models.User;
import core.context.ContextKey;
import core.context.ScenarioContext;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;
import testdata.UserData;

public class UserApiSteps {

    private final UserApi userApi;
    private final ScenarioContext context;

    public UserApiSteps(UserApi userApi, ScenarioContext context) {
        this.userApi = userApi;
        this.context = context;
    }

    @When("a new customer is registered through the API")
    public void aNewCustomerIsRegisteredThroughTheApi() {
        User user = UserData.newCustomer();
        context.set(ContextKey.CURRENT_USER, user);
        context.set(ContextKey.LAST_RESPONSE, userApi.register(user));
    }

    @Then("the response should contain the registered email")
    public void theResponseShouldContainTheRegisteredEmail() {
        User user = context.get(ContextKey.CURRENT_USER, User.class);
        assertThat(lastResponse().jsonPath().getString("email")).isEqualTo(user.email());
    }

    @Then("the response should not contain a password")
    public void theResponseShouldNotContainAPassword() {
        assertThat(lastResponse().jsonPath().getMap("$")).doesNotContainKey("password");
    }

    private Response lastResponse() {
        return context.get(ContextKey.LAST_RESPONSE, Response.class);
    }
}
