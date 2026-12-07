package stepdefinitions;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import pages.AccountPage;

import static org.assertj.core.api.Assertions.assertThat;

public class AccountSteps {

    private static final String ACCOUNT_PAGE_TITLE = "My account";

    private final AccountPage accountPage;

    public AccountSteps(AccountPage accountPage) {
        this.accountPage = accountPage;
    }

    @When("a guest opens the account page")
    public void guestOpensTheAccountPage() {
        accountPage.open();
    }

    @Then("the account page should be displayed")
    public void theAccountPageShouldBeDisplayed() {
        assertThat(accountPage.getPageTitle()).isEqualTo(ACCOUNT_PAGE_TITLE);
    }

}
