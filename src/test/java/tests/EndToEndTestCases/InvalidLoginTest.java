package tests.EndToEndTestCases;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.LoginPage;
import utils.WaitUtils;

import java.lang.reflect.Method;

public class InvalidLoginTest extends BaseTest {
    @BeforeMethod
    public void setupTest(Method method){
        WaitUtils.ReportManager.createTest(method.getName());
    }
    @Test

    public void testInvalidLogin(){
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login("wrongUser@test.com", "wrongpassword");

        Assert.assertTrue(loginPage.verifyLoginFailed(), "Login did not fail with invalid cred");

        WaitUtils.ReportManager.getTest().info("Login failed due to invalid cred");
    }
}
