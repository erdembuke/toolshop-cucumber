package stepdefinitions;

import io.cucumber.java.en.Then;
import pages.AdminDashboardPage;

import static org.assertj.core.api.Assertions.assertThat;

public class AdminSteps {

    private final AdminDashboardPage adminDashboardPage;


    public AdminSteps(AdminDashboardPage adminDashboardPage) {
        this.adminDashboardPage = adminDashboardPage;
    }

    @Then("the admin dashboard should be displayed")
    public void theAdminDashboardShouldBeDisplayed() {
        adminDashboardPage.waitUntilOpen();
        assertThat(adminDashboardPage.getCurrentUrl()).endsWith("/admin/dashboard");
        assertThat(adminDashboardPage.getHeading()).isEqualTo("Sales over the years");
    }
}
