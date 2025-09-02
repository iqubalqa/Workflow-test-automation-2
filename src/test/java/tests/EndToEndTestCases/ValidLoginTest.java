package tests.EndToEndTestCases;
import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.DashboardPage;
import pages.LoginPage;
import utils.WaitUtils;
import java.lang.reflect.Method;


public class ValidLoginTest extends BaseTest{


    @BeforeMethod
    public void setupTest(Method  method) {
        // create a new extent to test intstance
        WaitUtils.ReportManager.createTest(method.getName());
    }

        @Test
            public void testValidLogin(){
            LoginPage loginPage = new LoginPage(driver);
            loginPage.login("1Talent.hr@1rivet.com", "1TalentHR");

            Assert.assertTrue(loginPage.verifyLoginSuccess(), "Dashboard not open after valid login");
            WaitUtils.ReportManager.getTest().info("Login success with valid cred, Dashboard opened");

            // optionallly veridy navigation to dashboard
            DashboardPage dashboardPage = new DashboardPage(driver);
            Assert.assertTrue(dashboardPage.isDashboardLoaded(), "Dashboard not loaded after login");
            WaitUtils.ReportManager.getTest().info("Dashboard loaded successfully");
        }
    }
