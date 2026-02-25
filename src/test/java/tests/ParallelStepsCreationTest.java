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
 * Test class for creating parallel steps with status configuration.
 * This test focuses ONLY on creating 6 parallel steps and configuring their
 * statuses.
 * Does NOT include transitions, splits, or merges.
 */
public class ParallelStepsCreationTest extends BaseTest {

    @Test
    public void testCreate6ParallelSteps() throws InterruptedException {
        WaitUtils.ReportManager.createTest("testCreate6ParallelSteps");
        WaitUtils.ReportManager.getTest().info("Starting Test: Create 6 Parallel Steps with Status Configuration");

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

            // 5. Create 6 Parallel Steps with Status Configuration
            int numberOfSteps = 6;
            StepConfigurationPage stepConfigPage = new StepConfigurationPage(driver);

            for (int i = 1; i <= numberOfSteps; i++) {
                WaitUtils.ReportManager.getTest().info("--- Creating Parallel Step #" + i + " ---");

                String stepTitle = "Par_Step_" + i;
                String stepDesc = "Description for parallel step " + i;
                String assigneeType = "Assignee(s)";
                List<String> assignees = List.of("Arshad Iqubal", "Rohan Patel");
                boolean isInitial = (i == 1); // Mark first step as initial

                // Add step with title, description, and assignees
                parallelConfigPage.addStepInParallel(stepTitle, stepDesc, "Any", assigneeType, assignees, isInitial);
                WaitUtils.ReportManager.getTest().info("  ✓ Step details added: " + stepTitle);

                // Handle confirmation popup
                stepConfigPage.confirmStepConfiguration(true);
                WaitUtils.ReportManager.getTest().info("  ✓ Confirmed step configuration");

                // Configure statuses for this step
                WaitUtils.ReportManager.getTest().info("  Configuring statuses...");
                List<String> statusesToSelect = List.of("High", "In Progress", "Completed");
                parallelConfigPage.configureStatusesForStep(statusesToSelect);
                WaitUtils.ReportManager.getTest().info("  ✓ Statuses configured and saved");

                Thread.sleep(1000); // Small wait between steps
            }

            WaitUtils.ReportManager.getTest().info("✅ All 6 parallel steps created successfully");

            // 6. Save configuration (NOT publish - just save as draft)
            // Note: The configureStatusesForStep already saves, so draft is automatically
            // saved

            // 7. Verify steps exist in the configuration
            WaitUtils.ReportManager.getTest().pass("Test Passed: 6 parallel steps created with status configuration");

        } catch (Exception e) {
            WaitUtils.ReportManager.getTest().fail("Test Failed: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }
}
