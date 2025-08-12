package pages;

import base.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import utils.WaitUtils;

public class LoginPage {

    private WebDriver driver;
    private WaitUtils waitUtils;


    // === Locators (replace with real ones if different) ===
//        private By usernameInput = By.id("1talent.hr@1rivet.com");
//        private By passwordInput = By.id("1TalentHR");
//        private By loginButton = By.xpath("//*[@id='kc-login']");
//        private By dashboardHeader = By.xpath("//h1[contains(text(),'Dashboard')]"); // used to verify successful login

    private By usernameInput = By.xpath("//*[@id='username' or @name='1talent.hr@1rivet.com']");
    private By passwordInput = By.xpath("//*[@id='password' or @name='1TalentHR']");
    private By loginButton = By.xpath("//*[@id='kc-login']");
    private By dashboardHeader = By.xpath("//*[contains(@class, 'mantine-Text-root') and normalize-space(text())='Dashboard']");


    // === Constructor ===
    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.waitUtils = new WaitUtils(driver);
    }

//         === Page Actions ===

    public void enterUsername(String username) {
        waitUtils.sendKeysWhenReady(usernameInput, username);
    }

    public void enterPassword(String password) {
        waitUtils.sendKeysWhenReady(passwordInput, password);
    }

    public void clickLoginButton() {
        waitUtils.clickWhenReady(loginButton);
    }

    public void login(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickLoginButton();
    }

    //
    // === Verification (customize based on your app) ===
    public boolean verifyLoginSuccess() {
        try {
            WebElement dashboard = waitUtils.waitForVisibility(dashboardHeader);
            return dashboard.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
}

