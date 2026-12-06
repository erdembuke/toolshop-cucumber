package stepdefinitions;

import io.cucumber.java.en.Then;
import pages.AccountPage;

import static org.assertj.core.api.Assertions.assertThat;

public class AccountSteps {

    private static final String ACCOUNT_PAGE_TITLE = "My account";

    private final AccountPage accountPage;

    public AccountSteps(AccountPage accountPage) {
        this.accountPage = accountPage;
    }

    @Then("the account page should be displayed")
    public void theAccountPageShouldBeDisplayed() {
        assertThat(accountPage.getPageTitle()).isEqualTo(ACCOUNT_PAGE_TITLE);
    }

}
