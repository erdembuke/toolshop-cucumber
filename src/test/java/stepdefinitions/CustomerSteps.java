package stepdefinitions;

import core.context.ContextKey;
import core.context.ScenarioContext;
import io.cucumber.java.en.Given;
import testdata.UserSetup;

/**
 * Steps that prepare customers. Used by every feature that needs a logged-in user
 */
public class CustomerSteps {

    private final UserSetup userSetup;
    private final ScenarioContext context;


    public CustomerSteps(UserSetup userSetup, ScenarioContext context) {
        this.userSetup = userSetup;
        this.context = context;
    }

    @Given("a registered customer")
    public void aRegisteredCustomer() {
        context.set(ContextKey.CURRENT_USER, userSetup.registerNewCustomer());
    }

}
