package stepdefinitions;

import io.cucumber.java.en.Then;
import io.restassured.response.Response;
import state.ApiState;

import static org.assertj.core.api.Assertions.assertThat;

/** Checks that apply to the response of any API call. */
public class ApiCommonSteps {

    private final ApiState apiState;

    public ApiCommonSteps(ApiState apiState) {
        this.apiState = apiState;
    }

    @Then("the response status should be {int}")
    public void theResponseStatusShouldBe(int expectedStatus) {
        Response response = apiState.getLastResponse();
        assertThat(response.statusCode())
                .as("Status code. Body: %s", response.asString())
                .isEqualTo(expectedStatus);

    }

}
