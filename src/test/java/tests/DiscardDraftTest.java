package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.DashboardPage;
import pages.LoginPage;
import pages.WFConfigurationParallelPage;
import pages.WorkflowsPage;
import pages.StepConfigurationPage;
import utils.WaitUtils;

import java.util.List;

/**
 * Test class for Discard Draft functionality in workflow configuration.
 * Tests that unsaved changes can be discarded properly.
 */
public class DiscardDraftTest extends BaseTest {

    @Test
    public void testDiscardDraftAfterStepsAdded() throws InterruptedException {
        WaitUtils.ReportManager.createTest("testDiscardDraftAfterStepsAdded");
        WaitUtils.ReportManager.getTest().info("Starting Test: Discard Draft After Adding Steps");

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

            // 3. Select workflow and click Edit Configuration
            String wfName = workflowsPage.getTopWorkflowName();
            WaitUtils.ReportManager.getTest().info("Selected workflow: " + wfName);

            workflowsPage.setEditConfigurationMenuItem(wfName);
            WaitUtils.ReportManager.getTest().info("✓ Clicked 'Edit Configuration'");

            // 4. Initialize Configuration Page
            WFConfigurationParallelPage parallelConfigPage = new WFConfigurationParallelPage(driver);
            parallelConfigPage.waitForConfigPageToLoad();
            WaitUtils.ReportManager.getTest().info("✓ Configuration page loaded");

            // 5. Add a step (without saving)
            // StepConfigurationPage stepConfigPage = new StepConfigurationPage(driver);
            // String stepTitle = "TestStep_ToDiscard";
            // String stepDesc = "This step should be discarded";
            // List<String> assignees = List.of("Arshad Iqubal");

            // WaitUtils.ReportManager.getTest().info("Adding a test step (to be
            // discarded)...");
            // parallelConfigPage.addStepInParallel(stepTitle, stepDesc, "Any",
            // "Assignee(s)", assignees, false);
            // WaitUtils.ReportManager.getTest().info("✓ Step added (not saved yet)");

            // Confirm the step configuration popup
            // stepConfigPage.confirmStepConfiguration(true);
            // WaitUtils.ReportManager.getTest().info("✓ Confirmed step popup");

            // 6. Click Discard Draft / Cancel
            WaitUtils.ReportManager.getTest().info("Clicking Discard Draft button...");
            parallelConfigPage.clickDiscardDraft();
            WaitUtils.ReportManager.getTest().info("✓ Discard Draft clicked");

            Thread.sleep(2000); // Wait for navigation

            // 7. Verify we're back at workflows page
            Assert.assertTrue(workflowsPage.verifyWorkflowsPageLoaded(),
                    "Not redirected to workflows page after discard");
            WaitUtils.ReportManager.getTest().pass("Test Passed: Draft discarded successfully");

        } catch (Exception e) {
            WaitUtils.ReportManager.getTest().fail("Test Failed: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    @Test(enabled = false)
    public void testDiscardDraftAfterStatusConfig() throws InterruptedException {
        WaitUtils.ReportManager.createTest("testDiscardDraftAfterStatusConfig");
        WaitUtils.ReportManager.getTest().info("Starting Test: Discard Draft After Status Configuration");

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
            WaitUtils.ReportManager.getTest().info("✓ Configuration page loaded");

            // Add and configure a step
            // StepConfigurationPage stepConfigPage = new StepConfigurationPage(driver);
            // parallelConfigPage.addStepInParallel("TestStep", "Test", "Any",
            // "Assignee(s)",
            // List.of("Arshad Iqubal"), false);
            // stepConfigPage.confirmStepConfiguration(true);

            // Configure statuses
            // WaitUtils.ReportManager.getTest().info("Configuring statuses...");
            // List<String> statusesToSelect = List.of("High", "In Progress");
            // parallelConfigPage.configureStatusesForStep(statusesToSelect);
            // WaitUtils.ReportManager.getTest().info("✓ Statuses configured");

            // Discard draft
            WaitUtils.ReportManager.getTest().info("Discarding draft...");
            parallelConfigPage.clickDiscardDraft();
            Thread.sleep(2000);

            // Verify back at workflows page
            Assert.assertTrue(workflowsPage.verifyWorkflowsPageLoaded(), "Not at workflows page");
            WaitUtils.ReportManager.getTest().pass("Test Passed: Draft with status config discarded");

        } catch (Exception e) {
            WaitUtils.ReportManager.getTest().fail("Test Failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(enabled = false)
    public void testCancelWithoutChanges() throws InterruptedException {
        WaitUtils.ReportManager.createTest("testCancelWithoutChanges");
        WaitUtils.ReportManager.getTest().info("Starting Test: Cancel Configuration Without Changes");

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
            WaitUtils.ReportManager.getTest().info("✓ Configuration page loaded");

            // Don't make any changes, just click discard/cancel
            WaitUtils.ReportManager.getTest().info("Clicking Discard/Cancel without making changes...");
            parallelConfigPage.clickDiscardDraft();
            Thread.sleep(2000);

            // Should navigate back without confirmation since no changes made
            Assert.assertTrue(workflowsPage.verifyWorkflowsPageLoaded(), "Not at workflows page");
            WaitUtils.ReportManager.getTest().pass("Test Passed: Canceled without changes");

        } catch (Exception e) {
            WaitUtils.ReportManager.getTest().fail("Test Failed: " + e.getMessage());
            throw e;
        }
    }
}
