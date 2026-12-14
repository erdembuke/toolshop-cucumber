package stepdefinitions;

import state.UserState;
import io.cucumber.java.en.Given;
import testdata.UserSetup;

/**
 * Steps that prepare customers. Used by every feature that needs a logged-in user
 */
public class CustomerSteps {

    private final UserSetup userSetup;
    private final UserState userState;


    public CustomerSteps(UserSetup userSetup, UserState userState) {
        this.userSetup = userSetup;
        this.userState = userState;
    }

    @Given("a registered customer")
    public void aRegisteredCustomer() {
        userState.setCurrentUser(userSetup.registerNewCustomer());
    }

}
