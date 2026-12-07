package pages;

import org.openqa.selenium.By;

public class AccountPage extends BasePage {

    private static final String PATH = "/account";

    private static final By PAGE_TITLE = dataTest("page-title");

    public void open() {
        openPath(PATH);
    }

    public String getPageTitle() {
        return getText(PAGE_TITLE);
    }

}
