package testdata;

import api.UserApi;
import api.models.User;
import io.restassured.response.Response;

/**
 * Prepares users through the API before a scenario starts. A failure here is a setup problem,
 * not a test result, so it fails fast with IllegalStateException instead of assertion
 */
public class UserSetup {

    private static final int CREATED = 201;
    private static final int UNAUTHORIZED = 401;

    private final UserApi userApi;

    public UserSetup(UserApi userApi) {
        this.userApi = userApi;
    }

    public User registerNewCustomer() {
        User user = UserData.newCustomer();
        Response response = userApi.register(user);
        if (response.statusCode() != CREATED) {
            throw new IllegalStateException("Test data setup failed: register returned "
                    + response.statusCode() + " " + response.asString());
        }
        return user;
    }

    /**
     * Sends wrong-password logins through the API, e.g. to get an account locked before a UI check.
     */
    public void failLogins(User user, int times) {
        for (int attempt = 1; attempt <= times; attempt++) {
            Response response = userApi.login(user.email(), UserData.WRONG_PASSWORD);
            if (response.statusCode() != UNAUTHORIZED) {
                throw new IllegalStateException("Test data setup failed: failed login " + attempt +
                        " returned " + response.statusCode() + " " + response.asString());
            }
        }
    }

}
