package pages;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.WaitUtils;

import java.time.Duration;
import java.util.NoSuchElementException;
import java.util.concurrent.TimeoutException;

public class LoginPage {

    private WebDriver driver;
    private WaitUtils wait;


    // === Locators (replace with real ones if different) ===
//        private By usernameInput = By.id("1talent.hr@1rivet.com");
//        private By passwordInput = By.id("1TalentHR");
//        private By loginButton = By.xpath("//*[@id='kc-login']");
//        private By dashboardHeader = By.xpath("//h1[contains(text(),'Dashboard')]"); // used to verify successful login

    private By usernameInput = By.xpath("//*[@id='username' or @name='1talent.hr@1rivet.com']");
    private By passwordInput = By.xpath("//*[@id='password' or @name='1TalentHR']");
    private By loginButton = By.xpath("//*[@id='kc-login']");
    private By dashboardHeader = By.xpath("//*[contains(@class, 'mantine-Text-root') and normalize-space(text())='Dashboard']");
    private By errorMsg = By.xpath("//*[@id='input-error']");


    // === Constructor ===
    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WaitUtils(driver);
    }

//         === Page Actions ===

    public void enterUsername(String username) {
        wait.sendKeysWhenReady(usernameInput, username);
    }

    public void enterPassword(String password) {
        wait.sendKeysWhenReady(passwordInput, password);
    }

    public void clickLoginButton() {
        wait.clickWhenReady(loginButton);
    }

    public DashboardPage login(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickLoginButton();
        wait.waitForPageLoadComplete();
        return null;
    }

    //
    // === Verification (customize based on your app) ===
//    public boolean verifyLoginSuccess() {
//        try {
//            WebElement dashboard = wait.waitForVisibility(dashboardHeader);
//            return dashboard.isDisplayed();
//        } catch (Exception e) {
//            return false;
//        }
    public boolean verifyLoginSuccess() {
        try {
            WebElement dashboard = wait.until(ExpectedConditions
                    .visibilityOfElementLocated(dashboardHeader));
            return dashboard.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean verifyLoginFailed() {
        try {
            WebElement error = wait.until(ExpectedConditions
                    .visibilityOfElementLocated(errorMsg));
            return error.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
}


