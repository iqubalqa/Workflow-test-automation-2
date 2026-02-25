package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.DashboardPage;
import pages.LoginPage;
import pages.WFConfigurationParallelPage;
import pages.WorkflowsPage;
import utils.WaitUtils;

public class AddTransitionTest extends BaseTest {

    @Test
    public void testAddTransition() throws Exception {
        WaitUtils.ReportManager.createTest("testAddTransition");
        WaitUtils.ReportManager.getTest().info("Starting Test: Add Transition");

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

            // 5. Add Transition
            WaitUtils.ReportManager.getTest().info("Adding Transition between specific steps...");

            // Example names - User can modify these as needed or we can fetch them
            // dynamically
            // For this test, let's assume valid steps exist or use "Start" -> "High" ->
            // "End" if generic
            // Based on user request, they want to pass specific names.
            // I will use placeholders that are likely to exist or generic ones.
            // "Initial Step" is usually present.
            // Let's use standard naming or if previous tests created "Par_Step_1" etc.

            String fromStep = "Initial Step";
            String triggerStatus = "Any"; // Or specific status like "Done", "Approved"
            String toStep = "End Step"; // Or "Step 1"

            // To make it robust without hardcoding too much assumptions,
            // I'll add variables at top of test method that user can easily change.
            fromStep = "Par_Step_5";
            triggerStatus = "Completed";
            toStep = "Par_Step_6";

            WaitUtils.ReportManager.getTest()
                    .info("Transition: " + fromStep + " -> " + triggerStatus + " -> " + toStep);

            try {
                parallelConfigPage.addTransition(fromStep, triggerStatus, toStep);
                WaitUtils.ReportManager.getTest().info("✓ Transition added successfully");
            } catch (Exception e) {
                // If specific steps don't exist, we might fail.
                // Fallback to generic if user hasn't setup specific steps?
                // User asked to "pass steps name as i want", so I am enabling that capability.
                // Failing here confirms we tried to use specific names.
                throw e;
            }

            // 7. Verify
            // dashboardPage.ClickWorkflows();
            // Assert.assertTrue(workflowsPage.verifyWorkflowExists(wfName), "Workflow not
            // found after publish");
            // WaitUtils.ReportManager.getTest().pass("Test Passed: Transition added and
            // published");

            // } catch (Exception e) {
            // WaitUtils.ReportManager.getTest().fail("Test Failed: " + e.getMessage());
            // e.printStackTrace();
            // throw e;

        } finally {
            WaitUtils.ReportManager.getTest().info("Test Completed");
        }
    }
}
