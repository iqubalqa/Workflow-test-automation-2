package tests;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.DashboardPage;
import pages.LoginPage;
import pages.WFConfigurationParallelPage;
import pages.WorkflowsPage;
import utils.WaitUtils;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Test class for merge configuration in parallel workflows.
 *
 * Prerequisites: The workflow must already have a Parallel Split configured.
 * This test merges the same steps that were split in ParallelSplitTest:
 * ParallelSplitTest: Par_Step_1 --[split on "In Progress"]--> [Par_Step_2,
 * Par_Step_3]
 * ParallelMergeTest: [Par_Step_2, Par_Step_3] --[merge OR]--> Par_Step_4
 *
 * Merge Condition options in the UI: "AND" or "OR"
 */
public class ParallelMergeTest extends BaseTest {

    @Test
    public void testAddMerge() throws InterruptedException {
        WaitUtils.ReportManager.createTest("testAddMerge");
        WaitUtils.ReportManager.getTest().info("Starting Test: Add Merge");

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

            // 5. Add Merge
            //
            // Merge Condition: "AND" requires ALL steps to reach status before merging
            // "OR" requires ANY step to reach status before merging
            String mergeCondition = "OR";

            // Steps to merge (must match the steps used in ParallelSplitTest's nextSteps)
            java.util.List<String> stepsToMerge = java.util.List.of("Par_Step_2", "Par_Step_3");

            // Merge Rules: per-step status that triggers the merge.
            // Keys must exactly match step names; use LinkedHashMap to preserve order.
            // The status values ("Done", "Approved", etc.) must match what's
            // configured for those steps in the workflow statuses.
            Map<String, String> stepStatuses = new LinkedHashMap<>();
            stepStatuses.put("Par_Step_2", "Completed");
            stepStatuses.put("Par_Step_3", "In Progress");

            // Then Proceed to Step: the step the workflow continues to after merge
            String proceedToStep = "Par_Step_4";

            WaitUtils.ReportManager.getTest().info(
                    "Adding merge: condition=" + mergeCondition
                            + ", steps=" + stepsToMerge
                            + ", statuses=" + stepStatuses
                            + ", proceedTo=" + proceedToStep);

            parallelConfigPage.addMerge(mergeCondition, stepsToMerge, stepStatuses, proceedToStep);
            WaitUtils.ReportManager.getTest().info("✓ Merge added successfully");

            // 6. Publish (uncomment when ready to publish)
            // parallelConfigPage.clickPublishButton();
            // WaitUtils.ReportManager.getTest().info("✓ Workflow published");

            // 7. Verify workflow still exists after configuration
            dashboardPage.ClickWorkflows();
            Assert.assertTrue(workflowsPage.verifyWorkflowExists(wfName),
                    "Workflow not found after merge");
            WaitUtils.ReportManager.getTest().pass(
                    "Test Passed: Merge configured successfully with Merge Rules");

        } catch (Exception e) {
            WaitUtils.ReportManager.getTest().fail("Test Failed: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }
}
