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

public class ParallelConfigurationTest extends BaseTest {

    @Test
    public void testParallelWorkflowConfiguration() throws InterruptedException {
        WaitUtils.ReportManager.createTest("testParallelWorkflowConfiguration");
        WaitUtils.ReportManager.getTest().info("Starting Parallel Workflow Configuration Test");

        try {
            // 1. Login
            LoginPage loginPage = new LoginPage(driver);
            loginPage.login("arshad.iqubal@1rivet.com", "Professional@2AS");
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
            WaitUtils.ReportManager.getTest().info("Selecting top-most workflow: " + wfName);

            workflowsPage.setEditConfigurationMenuItem(wfName);
            WaitUtils.ReportManager.getTest().info("Clicked 'Edit Configuration' for: " + wfName);

            // 4. Initialize Parallel Configuration Page
            WFConfigurationParallelPage parallelConfigPage = new WFConfigurationParallelPage(driver);
            parallelConfigPage.waitForConfigPageToLoad();
            WaitUtils.ReportManager.getTest().info("Parallel Configuration page loaded");

            // 5. Add Steps and Configure Statuses
            int numberOfSteps = 6;
            StepConfigurationPage stepConfigPage = new StepConfigurationPage(driver);

            for (int i = 1; i <= numberOfSteps; i++) {
                WaitUtils.ReportManager.getTest().info("--- Processing Parallel Step #" + i + " ---");
                String stepTitle = "Par_Step_" + i;
                String stepDesc = "Desc " + i;
                String assigneeType = "Assignee(s)";
                List<String> assignees = List.of("Arshad Iqubal", "Rohan Patel");
                boolean isInitial = (i == 1);

                // Add Step (Title, Desc, Assignee) -> Clicks Save
                parallelConfigPage.addStepInParallel(stepTitle, stepDesc, "Any", assigneeType, assignees, isInitial);
                WaitUtils.ReportManager.getTest().info("Step details added for: " + stepTitle);

                // Handle Confirmation Popup (Click Yes)
                stepConfigPage.confirmStepConfiguration(true);
                WaitUtils.ReportManager.getTest().info("Confirmed Step Configuration popup");

                // Configure Statuses using Page Object method
                WaitUtils.ReportManager.getTest().info("Configuring statuses...");
                List<String> statusesToSelect = List.of("High", "In Progress", "Completed");
                parallelConfigPage.configureStatusesForStep(statusesToSelect);
                stepConfigPage.markInitialState("In Progress");
                // parallelConfigPage.isInitial("In Progress");
                WaitUtils.ReportManager.getTest().info("Status Configuration Saved");

                Thread.sleep(1000);
            }
            WaitUtils.ReportManager.getTest().info("All 6 parallel steps added and configured.");

            // 6. Add Transitions Between Steps
            WaitUtils.ReportManager.getTest().info("Configuring transitions between steps...");
            parallelConfigPage.configureTransitions(5);
            WaitUtils.ReportManager.getTest().info("All transitions configured");

            // New: Add Parallel Split
            WaitUtils.ReportManager.getTest().info("Adding dynamic parallel split...");
            parallelConfigPage.addParallelSplit(1);
            WaitUtils.ReportManager.getTest().info("Parallel split added");

            // 7. Publish
            parallelConfigPage.clickPublishButton();
            WaitUtils.ReportManager.getTest().info("Workflow Published");

            // 8. Verify
            dashboardPage.ClickWorkflows();
            Assert.assertTrue(workflowsPage.verifyWorkflowExists(wfName), "Workflow not found in list");
            WaitUtils.ReportManager.getTest().pass("Test Passed: Workflow configured and verified");

        } catch (Exception e) {
            WaitUtils.ReportManager.getTest().fail("Test Failed: " + e.getMessage());
            throw e;
        }
    }

    @Test(enabled = false)
    public void testTransitionsOnly() throws InterruptedException {
        WaitUtils.ReportManager.createTest("testTransitionsOnly");
        WaitUtils.ReportManager.getTest().info("Testing Transition Configuration Only");

        try {
            // 1. Login
            LoginPage loginPage = new LoginPage(driver);
            loginPage.login("arshad.iqubal@1rivet.com", "Professional@2AS");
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

            // 5. Configure Transitions ONLY
            WaitUtils.ReportManager.getTest().info("Configuring transitions between existing steps...");
            parallelConfigPage.configureTransitions(1);
            WaitUtils.ReportManager.getTest().info("1 transition configured");

            // New: Add Parallel Split
            WaitUtils.ReportManager.getTest().info("Adding dynamic parallel split...");
            parallelConfigPage.addParallelSplit(1);
            WaitUtils.ReportManager.getTest().info("Parallel split added");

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
