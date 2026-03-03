package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.DashboardPage;
import pages.LoginPage;
import pages.WFstatusConfigPage;
import utils.WaitUtils;

public class StatusConfigTest extends BaseTest {

    @Test
    public void testStatusConfiguration() throws InterruptedException {
        WaitUtils.ReportManager.createTest("testStatusConfiguration");
        WaitUtils.ReportManager.getTest().info("Starting Status Configuration Test");

        try {
            // 1. Login
            LoginPage loginPage = new LoginPage(driver);
            loginPage.login("arshad.iqubal@1rivet.com", "Professional@2AS");
            Assert.assertTrue(loginPage.verifyLoginSuccess(), "Login failed");
            WaitUtils.ReportManager.getTest().info("Login successful");

            // 2. Navigate to Statuses listing screen from dashboard
            DashboardPage dashboardPage = new DashboardPage(driver);
            dashboardPage.clickStatuses();
            WaitUtils.ReportManager.getTest().info("Navigated to Statuses listing screen");

            // 3. Click on "Create Status" button
            WFstatusConfigPage statusPage = new WFstatusConfigPage(driver);
            statusPage.clickCreateStatus();
            WaitUtils.ReportManager.getTest().info("Clicked on Create Status button");

            // String workflowName = "Workflow_" + generateRandomText(6);
            // System.out.println(workflowName);

            // 4. Fill Status Name, Description, Color Code and Save
            statusPage.configureStatus(
                    "WF" + System.getProperty("user.name"),
                    "Automatically created status for testing",
                    "#FF4D4D");
            WaitUtils.ReportManager.getTest().info("Filled and saved status details");

            WaitUtils.ReportManager.getTest().pass("Status created and saved successfully");

        } catch (Exception e) {
            WaitUtils.ReportManager.getTest().fail("Test Failed: " + e.getMessage());
            throw e;
        }
    }
}
