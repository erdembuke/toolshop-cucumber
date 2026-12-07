package pages;

import org.openqa.selenium.By;

public class LoginPage extends BasePage {
    // Path
    private static final String PATH = "/auth/login";

    // Locators
    private static final By EMAIL_INPUT = dataTest("email");
    private static final By PASSWORD_INPUT = dataTest("password");
    private static final By LOGIN_BUTTON = dataTest("login-submit");
    private static final By ERROR_MESSAGE = dataTest("login-error");

    // Methods

    public void open() {
        openPath(PATH);
    }

    public void loginAs(String email, String password) {
        type(EMAIL_INPUT, email);
        type(PASSWORD_INPUT, password);
        click(LOGIN_BUTTON);
    }

    public String getErrorMessage() {
        return getText(ERROR_MESSAGE);
    }

    /** Validation message under a form field: "email" reads [data-test='email-error']. */
    public String getFieldError(String field) {
        return getText(dataTest(field + "-error"));
    }

    /** Waits until the browser is on the login page and the form is rendered. */
    public void waitUntilOpen() {
        waitForUrlContaining(PATH);
        waitForVisible(EMAIL_INPUT);
    }

}
