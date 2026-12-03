package stepdefinitions;

import static org.assertj.core.api.Assertions.assertThat;

import core.context.ContextKey;
import core.context.ScenarioContext;
import io.cucumber.java.en.Then;
import io.restassured.response.Response;

/** Checks that apply to the response of any API call. */
public class ApiCommonSteps {

    private final ScenarioContext context;

    public ApiCommonSteps(ScenarioContext context) {
        this.context = context;
    }

    @Then("the response status should be {int}")
    public void theResponseStatusShouldBe(int expectedStatus) {
        Response response = context.get(ContextKey.LAST_RESPONSE, Response.class);
        assertThat(response.statusCode())
                .as("Status code. Body: %s", response.asString())
                .isEqualTo(expectedStatus);

    }

}
