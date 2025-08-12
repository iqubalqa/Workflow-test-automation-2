package tests;

import base.BaseTest;
import org.openqa.selenium.support.ui.Wait;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.DashboardPage;
import pages.LoginPage;
import utils.WaitUtils;

public class LoginTest extends BaseTest {

    @Test
    public void ValidLogin(){

        LoginPage loginPage = new LoginPage(driver);
        loginPage.login("1talent.hr@1rivet.com", "1TalentHR");
        Assert.assertTrue(loginPage.verifyLoginSuccess(), "Login failed or Dashboard not open");

        WaitUtils waitUtils = new WaitUtils(driver);
        waitUtils.waitForPageLoadComplete();




        DashboardPage dashboardPage = new DashboardPage(driver);
        dashboardPage.ClickWorkflows();


    }

}
