package tests;

import base.BaseTest;
import org.testng.annotations.Test;
import pages.*;

import java.util.Arrays;

public class EditConfigurationTest extends BaseTest {

    @Test
    public void testEditWorkflow_AddStep() throws InterruptedException {

        System.out.println("\n" + "=".repeat(70));
        System.out.println("TEST: ADD AND CONFIGURE WORKFLOW STEPS");
        System.out.println("=".repeat(70) + "\n");

        try {
            // ============================================================
            // STEP 1: Login
            // ============================================================
            LoginPage loginPage = new LoginPage(driver);
            loginPage.login("1talent.hr@1rivet.com", "1TalentHR");
            System.out.println(" Step 1: Login successful\n");
            Thread.sleep(1000);

            // ============================================================
            // STEP 2: Navigate to Workflows
            // ============================================================
            DashboardPage dashboardPage = new DashboardPage(driver);
            dashboardPage.ClickWorkflows();
            System.out.println(" Step 2: Navigated to Workflows page\n");
            Thread.sleep(1000);

            // ============================================================
            // STEP 3: Verify Workflows Page and Select Workflow
            // ============================================================
            WorkflowsPage workflowsPage = new WorkflowsPage(driver);
            workflowsPage.verifyWorkflowsPageLoaded();

            String topWorkflowName = workflowsPage.getTopWorkflowName();
            System.out.println(" Step 3: Workflows page loaded. Selected workflow: " + topWorkflowName + "\n");

            workflowsPage.setEditConfigurationMenuItem(topWorkflowName);
            System.out.println(" Step 4: Opened workflow configuration\n");
            Thread.sleep(2000);

            // ============================================================
            // STEP 5: Initialize Configuration Pages
            // ============================================================
            WFConfigurationPage wfConfigurationPage = new WFConfigurationPage(driver);
            StepConfigurationPage stepConfigurationPage = new StepConfigurationPage(driver);

            wfConfigurationPage.waitForConfigPageToLoad();
            System.out.println(" Step 5: Workflow configuration page loaded\n");
            Thread.sleep(1000);

            // ============================================================
            // STEP 6: Add and Configure First Step - HR Approval
            // ============================================================
            System.out.println("▶ Step 6: Adding HR Approval step...");

            wfConfigurationPage.clickAddStepByIndex(1);
            wfConfigurationPage.addStep(
                    "HR Approval",
                    "Approval from HR required",
                    "Any",
                    Arrays.asList("Arshad Iqubal", "Rohan Patel"));

            // Handle confirmation popup
            stepConfigurationPage.confirmStepConfiguration(true);

            // Configure statuses and transitions
            stepConfigurationPage.selectStatuses(Arrays.asList("In Progress", "Completed"));
            stepConfigurationPage.markInitialState("In Progress");
            stepConfigurationPage.markAllCheckboxesForStatus("In Progress");
            stepConfigurationPage.markAllCheckboxesForStatus("Completed");
            stepConfigurationPage.saveConfiguration();

            System.out.println(" Step 6: HR Approval step configured successfully\n");

            // Wait for config page to reload before adding next step
            wfConfigurationPage.waitForConfigPageToLoad();
            Thread.sleep(2000);

            // Additional stability wait to ensure page state is fully settled
            Thread.sleep(1000);
            System.out.println("   Page fully stabilized, ready for second step\n");

            // ============================================================
            // STEP 7: Add and Configure Second Step - Manager Review
            // ============================================================
            System.out.println("▶ Step 7: Adding Manager Review step...");

            // Calculate dynamic index for second step
            // This ensures the test works whether starting clean or with pre-existing
            // manual steps
            int plusButtonCount = wfConfigurationPage.getPlusButtonCount();
            System.out.println("  ℹ️ Current plus button count: " + plusButtonCount);
            System.out.println("  ℹ️ Adding second step at index: " + plusButtonCount + " (before End node)");

            wfConfigurationPage.clickAddStepByIndex(plusButtonCount - 1);
            wfConfigurationPage.addStep(
                    "Manager Review",
                    "Review by Manager",
                    "All",
                    Arrays.asList("Tanya Savjani", "Rohan Patel"));

            // Handle confirmation popup
            stepConfigurationPage.confirmStepConfiguration(true);

            // Configure statuses and transitions
            stepConfigurationPage.selectStatuses(Arrays.asList("New", "Confirmed"));
            stepConfigurationPage.markInitialState("New");
            stepConfigurationPage.markAllCheckboxesForStatus("New");
            stepConfigurationPage.markAllCheckboxesForStatus("Confirmed");
            stepConfigurationPage.saveConfiguration();

            System.out.println(" Step 7: Manager Review step configured successfully\n");

            // ============================================================
            // STEP 8: Add Step Transition
            // ============================================================
            System.out.println("▶ Step 8: Adding Step Transition...");
            wfConfigurationPage.clickAddStepTransition();
            System.out.println(" Step 8: Step Transition added successfully\n");
            Thread.sleep(1000);

            // ============================================================
            // STEP 9: Publish Workflow
            // ============================================================
            System.out.println("▶ Step 9: Publishing Workflow...");
            wfConfigurationPage.clickPublishButton();
            System.out.println(" Step 9: Workflow published successfully\n");
            Thread.sleep(2000);

            // ============================================================
            // TEST COMPLETED
            // ============================================================
            System.out.println("\n" + "=".repeat(70));
            System.out.println("🎉 TEST COMPLETED SUCCESSFULLY");
            System.out.println("=".repeat(70) + "\n");

        } catch (Exception e) {
            System.out.println("\n" + "=".repeat(70));
            System.out.println("❌ TEST FAILED");
            System.out.println("=".repeat(70));
            System.out.println("Error: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }
}
