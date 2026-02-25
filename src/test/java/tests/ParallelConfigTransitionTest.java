package tests;

import java.sql.Driver;

import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.annotations.Test;

import base.BaseTest;
import pages.DashboardPage;
import pages.LoginPage;
import pages.WFConfigurationParallelPage;
import pages.WorkflowsPage;
import utils.WaitUtils;

public class ParallelConfigTransitionTest extends BaseTest {

    @Test
    public void testTransitionsOnly() throws InterruptedException {
        WaitUtils.ReportManager.createTest("testTransitionsOnly");
        WaitUtils.ReportManager.getTest().info("Testing Transition Configuration Only");

        try {
            // 1. Login
            LoginPage loginPage = new LoginPage(driver);
            loginPage.login("1talent.hr@1rivet.com", "1TalentHR");
            Assert.assertTrue(loginPage.verifyLoginSuccess(), "Login failed");
            WaitUtils.ReportManager.getTest().info("Login successful");

            // 2. Navigate to Workflows
            DashboardPage dashboardPage = new DashboardPage(driver);
            dashboardPage.ClickWorkflows();
            WorkflowsPage workflowsPage = new WorkflowsPage(driver);
            Assert.assertTrue(workflowsPage.verifyWorkflowsPageLoaded(), "Workflows page not loaded");
            WaitUtils.ReportManager.getTest().info("Navigated to Workflows page");

            // 3. Select Top-most Workflow and click Edit Configuration
            String wfName = workflowsPage.getTopWorkflowName();
            WaitUtils.ReportManager.getTest().info("Selecting workflow: " + wfName);

            workflowsPage.setEditConfigurationMenuItem(wfName);
            WaitUtils.ReportManager.getTest().info("Clicked 'Edit Configuration'");

            // 4. Initialize Parallel Configuration Page
            WFConfigurationParallelPage parallelConfigPage = new WFConfigurationParallelPage(driver);
            parallelConfigPage.waitForConfigPageToLoad();
            WaitUtils.ReportManager.getTest().info("Configuration page loaded");

            // 5. Configure Transitions, Split and Merge
            WaitUtils.ReportManager.getTest().info("Configuring transitions...");
            parallelConfigPage.configureTransitions(1);

            /*
             * WaitUtils.ReportManager.getTest().
             * info("Adding dynamic parallel split (2 next steps)...");
             * parallelConfigPage.addParallelSplit(2);
             * 
             * WaitUtils.ReportManager.getTest().info("Adding dynamic merge (2 steps)...");
             * parallelConfigPage.addMerge(2);
             */

            WaitUtils.ReportManager.getTest().info("Transitions, Split and Merge configured");

            // 6. Publish
            parallelConfigPage.clickPublishButton();
            WaitUtils.ReportManager.getTest().info("Workflow Published");

            // 7. Verify
            dashboardPage.ClickWorkflows();
            Assert.assertTrue(workflowsPage.verifyWorkflowExists(wfName), "Workflow not found in list");
            WaitUtils.ReportManager.getTest().pass("Test Passed: Transitions configured and workflow published");

        } catch (Exception e) {
            WaitUtils.ReportManager.getTest().fail("Test Failed: " + e.getMessage());
            throw e;
        }
    }
}
