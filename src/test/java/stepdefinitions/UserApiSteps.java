package stepdefinitions;

import static org.assertj.core.api.Assertions.assertThat;

import api.UserApi;
import api.models.User;
import state.ApiState;
import state.UserState;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import testdata.UserData;

public class UserApiSteps {

    private final UserApi userApi;
    private final ApiState apiState;
    private final UserState userState;

    public UserApiSteps(UserApi userApi, ApiState apiState, UserState userState) {
        this.userApi = userApi;
        this.apiState = apiState;
        this.userState = userState;
    }

    @When("a new customer is registered through the API")
    public void aNewCustomerIsRegisteredThroughTheApi() {
        User user = UserData.newCustomer();
        userState.setCurrentUser(user);
        apiState.setLastResponse(userApi.register(user));
    }

    @Then("the response should contain the registered email")
    public void theResponseShouldContainTheRegisteredEmail() {
        User user = userState.getCurrentUser();
        assertThat(apiState.getLastResponse().jsonPath().getString("email")).isEqualTo(user.email());
    }

    @Then("the response should not contain a password")
    public void theResponseShouldNotContainAPassword() {
        assertThat(apiState.getLastResponse().jsonPath().getMap("$")).doesNotContainKey("password");
    }


}
