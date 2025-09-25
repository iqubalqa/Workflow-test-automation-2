package tests.EndToEndTestCases;

import base.BaseTest;
import lombok.extern.java.Log;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.DashboardPage;
import pages.LoginPage;
import pages.WorkflowsPage;
import utils.WaitUtils;

import java.lang.reflect.Method;

import static utils.WaitUtils.ReportManager.test;

public class NavigateToWF extends BaseTest{
    @BeforeMethod
    public void setUpTest(Method method){
        WaitUtils.ReportManager.createTest(method.getName());
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login("1Talent.hr@1rivet.com", "1TalentHR");
        Assert.assertTrue(loginPage.verifyLoginSuccess(), "Login failed, Dashboard not open");
    }

    @Test
    public void testNavigateToWorkflowListing(){
        DashboardPage dashboardPage = new DashboardPage(driver);
        dashboardPage.ClickWorkflows();

        WorkflowsPage workflowsPage = new WorkflowsPage(driver);
        Assert.assertTrue(workflowsPage.verifyWorkflowsPageLoaded(), "Workflow page not loaded");
        WaitUtils.ReportManager.getTest().info("Navigation success to workflows");
    }
}
