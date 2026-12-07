package pages;

public class AdminDashboardPage extends BasePage {

    // Path
    private static final String PATH = "/admin/dashboard";


    public void waitUntilOpen() {
        waitForUrlContaining(PATH);
        waitForVisible(HEADING);
    }
}
