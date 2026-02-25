package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.DashboardPage;
import pages.LoginPage;
import pages.WFConfigurationParallelPage;
import pages.WorkflowsPage;
import utils.WaitUtils;

/**
 * Test class for publishing a parallel workflow.
 *
 * Prerequisites: The workflow must already be fully configured (Steps, Split,
 * Merge, Transitions). The "Publish" toolbar button is disabled until the
 * workflow is complete — this test waits for it to become enabled.
 *
 * Publish flow:
 * 1. Click the enabled "Publish" toolbar button
 * 2. Publish-confirmation modal opens
 * 3. Select an Effective Date from the date picker (today by default)
 * 4. Click "Publish" inside the modal (enabled only after date is selected)
 */
public class PublishParallelWorkflowTest extends BaseTest {

    @Test
    public void testPublishWithTodayDate() throws InterruptedException {
        WaitUtils.ReportManager.createTest("testPublishWithTodayDate");
        WaitUtils.ReportManager.getTest().info("Starting Test: Publish Parallel Workflow (today's date)");

        try {
            // 1. Login
            LoginPage loginPage = new LoginPage(driver);
            loginPage.login("arshad.iqubal@1rivet.com", "Professional@2AS");
            Assert.assertTrue(loginPage.verifyLoginSuccess(), "Login failed");
            WaitUtils.ReportManager.getTest().info("✓ Login successful");

            // 2. Navigate to Workflows
            DashboardPage dashboardPage = new DashboardPage(driver);
            dashboardPage.ClickWorkflows();
            WorkflowsPage workflowsPage = new WorkflowsPage(driver);
            Assert.assertTrue(workflowsPage.verifyWorkflowsPageLoaded(), "Workflows page not loaded");
            WaitUtils.ReportManager.getTest().info("✓ Navigated to Workflows page");

            // 3. Open Edit Configuration for the top workflow
            String wfName = workflowsPage.getTopWorkflowName();
            WaitUtils.ReportManager.getTest().info("Selected workflow: " + wfName);
            workflowsPage.setEditConfigurationMenuItem(wfName);
            WaitUtils.ReportManager.getTest().info("✓ Clicked 'Edit Configuration'");

            // 4. Initialize the parallel configuration page
            WFConfigurationParallelPage parallelConfigPage = new WFConfigurationParallelPage(driver);
            parallelConfigPage.waitForConfigPageToLoad();
            WaitUtils.ReportManager.getTest().info("✓ Configuration page loaded");

            // 5. Publish with today's date as the effective date
            // publishWorkflow(0) = today, publishWorkflow(1) = tomorrow, etc.
            WaitUtils.ReportManager.getTest().info("Publishing workflow with today's effective date...");
            parallelConfigPage.publishWorkflow(0);
            WaitUtils.ReportManager.getTest().info("✓ Publish flow completed");

            // 6. Verify the workflow still exists (confirms publish didn't break
            // navigation)
            dashboardPage.ClickWorkflows();
            Assert.assertTrue(workflowsPage.verifyWorkflowExists(wfName),
                    "Workflow '" + wfName + "' not found after publish");

            WaitUtils.ReportManager.getTest().pass(
                    "Test Passed: Workflow '" + wfName + "' published successfully");

        } catch (Exception e) {
            WaitUtils.ReportManager.getTest().fail("Test Failed: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    /**
     * Publishes the workflow with a future effective date (e.g., 7 days from
     * today).
     * Useful when the workflow's business rules require a future start date.
     */
    @Test(enabled = false) // Enable when a future-date publish scenario is needed
    public void testPublishWithFutureDate() throws InterruptedException {
        WaitUtils.ReportManager.createTest("testPublishWithFutureDate");
        WaitUtils.ReportManager.getTest().info("Starting Test: Publish Parallel Workflow (future date)");

        try {
            LoginPage loginPage = new LoginPage(driver);
            loginPage.login("arshad.iqubal@1rivet.com", "Professional@2AS");
            Assert.assertTrue(loginPage.verifyLoginSuccess(), "Login failed");

            DashboardPage dashboardPage = new DashboardPage(driver);
            dashboardPage.ClickWorkflows();
            WorkflowsPage workflowsPage = new WorkflowsPage(driver);

            String wfName = workflowsPage.getTopWorkflowName();
            workflowsPage.setEditConfigurationMenuItem(wfName);

            WFConfigurationParallelPage parallelConfigPage = new WFConfigurationParallelPage(driver);
            parallelConfigPage.waitForConfigPageToLoad();

            // Publish with effective date 7 days from today
            int daysFromToday = 7;
            WaitUtils.ReportManager.getTest().info(
                    "Publishing with effective date " + daysFromToday + " days from today...");
            parallelConfigPage.publishWorkflow(daysFromToday);

            dashboardPage.ClickWorkflows();
            Assert.assertTrue(workflowsPage.verifyWorkflowExists(wfName),
                    "Workflow '" + wfName + "' not found after publish");

            WaitUtils.ReportManager.getTest().pass(
                    "Test Passed: Workflow '" + wfName + "' published with future date");

        } catch (Exception e) {
            WaitUtils.ReportManager.getTest().fail("Test Failed: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }
}
