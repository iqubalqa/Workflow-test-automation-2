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

/**
 * Test class for adding a Branch configuration to a parallel workflow.
 *
 * A Branch lets one step route to different next steps depending on
 * which status that step reaches:
 *
 * From Step (e.g. Par_Step_1)
 * ├─ If Status is "In Progress" → Par_Step_2
 * └─ If Status is "Done" → Par_Step_3
 *
 * Prerequisites: The workflow must already have at least the "From Step"
 * and all target "Next Step" steps created.
 *
 * At least 2 Branch Rules are required by the UI.
 */
public class addBranchTest extends BaseTest {

    @Test
    public void testAddBranch() throws InterruptedException {
        WaitUtils.ReportManager.createTest("testAddBranch");
        WaitUtils.ReportManager.getTest().info("Starting Test: Add Branch");

        System.out.println("\n" + "=".repeat(70));
        System.out.println("TEST: ADD BRANCH");
        System.out.println("=".repeat(70) + "\n");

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
            Assert.assertTrue(workflowsPage.verifyWorkflowsPageLoaded(),
                    "Workflows page not loaded");
            WaitUtils.ReportManager.getTest().info("✓ Navigated to Workflows page");

            // 3. Select the top workflow and open Edit Configuration
            String wfName = workflowsPage.getTopWorkflowName();
            WaitUtils.ReportManager.getTest().info("Selected workflow: " + wfName);
            workflowsPage.setEditConfigurationMenuItem(wfName);
            WaitUtils.ReportManager.getTest().info("✓ Clicked 'Edit Configuration'");

            // 4. Initialize the parallel configuration page
            WFConfigurationParallelPage parallelConfigPage = new WFConfigurationParallelPage(driver);
            parallelConfigPage.waitForConfigPageToLoad();
            WaitUtils.ReportManager.getTest().info("✓ Configuration page loaded");

            // 5. Define the branch rules
            // ─────────────────────────────────────────────────────────────
            // fromStep : the step at which the workflow branches
            // branchRules : LinkedHashMap preserves insertion order
            // key = "If Status is" value (status name)
            // value = "Next Step" value (step name)
            // At least 2 rules must be added.
            // ─────────────────────────────────────────────────────────────
            String fromStep = "Par_Step_6";

            LinkedHashMap<String, String> branchRules = new LinkedHashMap<>();
            branchRules.put("In Progress", "Par_Step_7"); // Rule 1
            branchRules.put("Done", "Par_Step_8"); // Rule 2

            WaitUtils.ReportManager.getTest().info(
                    "Adding branch: fromStep=" + fromStep + ", rules=" + branchRules);

            parallelConfigPage.addBranch(fromStep, branchRules);
            WaitUtils.ReportManager.getTest().info("✓ Branch added successfully");

            // 6. Verify workflow is still accessible
            dashboardPage.ClickWorkflows();
            Assert.assertTrue(workflowsPage.verifyWorkflowExists(wfName),
                    "Workflow '" + wfName + "' not found after adding branch");

            WaitUtils.ReportManager.getTest().pass(
                    "Test Passed: Branch configured successfully on '" + wfName + "'");

        } catch (Exception e) {
            WaitUtils.ReportManager.getTest().fail("Test Failed: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }
}
