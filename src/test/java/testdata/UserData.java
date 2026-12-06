package testdata;

import api.models.Address;
import api.models.User;

import java.util.UUID;

/**
 * Builds test users. Every user gets a unique email, so parallel scenarios never share an account
 */
public final class UserData {

    public static final String DEFAULT_PASSWORD = "Strong@Pass123";
    public static final String WRONG_PASSWORD = "Wrong@Pass123";

    private UserData() {

    }

    public static User newCustomer() {
        Address address = new Address("Damrak", "1", "Amsterdam",
                "Noord-Holland", "NL", "1012AB");
        return new User("Ebuke", "TestUser", "1990-01-15",
                "0612345678", uniqueEmail(), DEFAULT_PASSWORD, address);
    }

    public static String uniqueEmail() {
        return "ebuke+" + UUID.randomUUID() + "@example.com";
    }


}
