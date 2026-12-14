package state;

import io.restassured.response.Response;

/**
 * The last API response of the current scenario,
 * so a "Then" step can check what a "When" step received
 */
public class ApiState {

    private Response lastResponse;

    public void setLastResponse(Response response) {
        this.lastResponse = response;
    }

    public Response getLastResponse() {
        if (lastResponse == null) {
            throw new IllegalStateException("No API call has been made in this scenario yet");
        }
        return lastResponse;
    }

}
