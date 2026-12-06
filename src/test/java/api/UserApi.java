package api;

import api.models.LoginRequest;
import api.models.User;
import io.restassured.response.Response;

/** Calls to the /users endpoints. */
public class UserApi extends ApiClient {

    public Response register(User user) {
        return request().body(user).post("/users/register");
    }

    public Response login(String email, String password) {
        return request().body(new LoginRequest(email, password)).post("/users/login");
    }

    public Response getCurrentUser(String token) {
        return authorizedRequest(token).get("/users/me");
    }
}
