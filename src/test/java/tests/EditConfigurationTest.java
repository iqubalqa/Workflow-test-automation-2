package tests;

import base.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.annotations.Test;
import pages.*;

import java.util.Arrays;
import java.util.List;

public class EditConfigurationTest extends BaseTest {

    @Test
    public void testEditWorkflow_AddStep() throws InterruptedException {

        // --- Step 1: Login ---
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login("1talent.hr@1rivet.com", "1TalentHR");

        // --- Step 2: Navigate to Workflows ---
        DashboardPage dashboardPage = new DashboardPage(driver);
        dashboardPage.ClickWorkflows();

        WorkflowsPage workflowsPage = new WorkflowsPage(driver);
        workflowsPage.verifyWorkflowsPageLoaded();


        // Get top workflow and edit configuration
        String topWorkflowName = workflowsPage.getTopWorkflowName();
        workflowsPage.setEditConfigurationMenuItem(topWorkflowName);

        // --- Step 3: Workflow Configuration Page ---
        WFConfigurationPage wfConfigurationPage = new WFConfigurationPage(driver);
        StepConfigurationPage stepConfigurationPage = new StepConfigurationPage(driver);
        wfConfigurationPage.waitForConfigPageToLoad();
        System.out.println("Workflow configuration page loaded successfully");

//        STEP -1 Add and Configure HR Approval

        wfConfigurationPage.clickAddStepByIndex(1);
        // --- Add Step 1 ---
//        wfConfigurationPage.openAddStep();
        wfConfigurationPage.addStep(
                "HR Approval",
                "Approval from HR required",
                "Any",
                Arrays.asList("Arshad Iqubal", "Rohan Patel")
        );
        stepConfigurationPage.confirmStepConfiguration(true); // Click 'Yes'
        stepConfigurationPage.selectStatuses(Arrays.asList("In Progress", "Completed"));
        stepConfigurationPage.markInitialState("In Progress");
        stepConfigurationPage.markAllCheckboxesForStatus("In Progress");
        stepConfigurationPage.markAllCheckboxesForStatus("Completed");
        stepConfigurationPage.saveConfiguration();

        System.out.println("✅ Step 1 (HR Approval) configuration completed and saved successfully.");
//        wait for config page to reload before adding next step
        wfConfigurationPage.waitForConfigPageToLoad();
        Thread.sleep(2000);

//        STEP-2 Add and Configure Manager review------------------------------
        wfConfigurationPage.clickAddStepByIndex(2); // Click 2nd plus button
//        wfConfigurationPage.openAddStep();

        wfConfigurationPage.addStep(
                "Manager Review",
                "Review by Manager",
                "All",
                Arrays.asList("Tanya Savjani", "Rohan Patel"));

//        Configure step 2
        stepConfigurationPage.confirmStepConfiguration(true);
        stepConfigurationPage.selectStatuses(Arrays.asList("New", "Confirmed"));
        stepConfigurationPage.markInitialState("New");
        stepConfigurationPage.markAllCheckboxesForStatus("New");
        stepConfigurationPage.markAllCheckboxesForStatus("Confirmed");
        stepConfigurationPage.saveConfiguration();

        System.out.println("✅ Step 2 (Manager Review) configuration completed and saved successfully.");
        System.out.println("🎉 Workflow configuration test completed successfully.");
    }
}









//
//        stepConfigurationPage.saveConfiguration();
//        System.out.println("✅ Step 1 (HR Approval) configuration completed and saved successfully.");
//
//        // --- Step 5: Wait for Configuration Page and Add Step 2 ---
//        wfConfigurationPage.waitForConfigPageToLoad();
//        wfConfigurationPage.clickAddStepByIndex(2);
//        wfConfigurationPage.openAddStep(2);
//
//        );
//
//        // --- Step 6: Configure Step 2 ---
//
//
//        System.out.println("✅ Step 2 (Manager Review) configuration completed and saved successfully.");
//
//        System.out.println("🎉 Workflow configuration test completed successfully.");


























//package tests;
//
//import base.BaseTest;
//import org.openqa.selenium.By;
//import org.openqa.selenium.WebElement;
//import org.testng.annotations.Test;
//import pages.*;
//
//import java.util.*;
//
//public class EditConfigurationTest extends BaseTest {
//
//    @Test
//    public void testEditWorkflow_AddStep() {
//
//        // Login steps if BaseTest does not have handle Login
//        LoginPage loginPage = new LoginPage(driver);
//        loginPage.login("1talent.hr@1rivet.com", "1TalentHR");
//
//
//        // Wait for dashboard to load
//        DashboardPage dashboardPage = new DashboardPage(driver);
//        dashboardPage.ClickWorkflows();
//
//        WorkflowsPage workflowsPage = new WorkflowsPage(driver);
//        workflowsPage.verifyWorkflowsPageLoaded();
//        List<WebElement> workflows = driver.findElements(By.xpath("//table//tr/td[0]"));
//        for (WebElement wf : workflows) {
//            System.out.println("Workflow: " + wf.getText());
//        }
////        workflowsPage.getTopWorkflowName();
////        workflowsPage.setEditConfigurationMenuItem("Loan Application4");
//        // get the top workflow name from the list
//        String topWorkflowName = workflowsPage.getTopWorkflowName();
//        // pass it for edit
//        workflowsPage.setEditConfigurationMenuItem(topWorkflowName);
//
//
//        WFConfigurationPage wfConfigurationPage = new WFConfigurationPage(driver);
////      wfConfigurationPage.openAddStep("Loan Application4");
//        wfConfigurationPage.waitForConfigPageToLoad();
//        List<WebElement> rows = driver.findElements(By.xpath("//table//tr"));
//        for (WebElement r : rows) System.out.println("ROW: " + r.getText());
//
//        wfConfigurationPage.waitForConfigPageToLoad();
//        wfConfigurationPage.openAddStep();
//
//
//        wfConfigurationPage.addStep("HR Approval",
//                "Approval From HR required",
//                "Any",
//                Arrays.asList("Arshad Iqubal", "Rohan Patel"));
//
//        // for adding second step-------
//        // Step 2
////        wfConfigurationPage.addStep(
////                "Manager Review",
////                "Review by Manager",
////                "All",
////                Arrays.asList("Tanya Savjani", "Rohan Patel")
////        );
//
////        wfConfigurationPage.ClickSaveButton();
//
////    stepConfigurationPage flow
//        StepConfigurationPage stepConfigurationPage = new StepConfigurationPage(driver);
//        stepConfigurationPage.confirmStepConfiguration(true);
//        stepConfigurationPage.selectStatuses(Arrays.asList("In Progress", "Completed"));
//
//        stepConfigurationPage.markInitialState("In Progress");
////
//
//        stepConfigurationPage.markAllCheckboxesForStatus("In Progress");
//
//        stepConfigurationPage.markAllCheckboxesForStatus("Completed");
//
//
//
//
//        System.out.println("Step 1(HR Approval) configuration completed and saved successfully.");
//
////        --------Add step 2 after completing one step configuration-------
//        wfConfigurationPage.waitForConfigPageToLoad();
//        wfConfigurationPage.openAddStep();
//
//        wfConfigurationPage.addStep(
//                "Manager Review",
//                "Review by Manager",
//                "All",
//                Arrays.asList("Tanya Savjani", "Rohan Patel")
//        );
//        stepConfigurationPage.confirmStepConfiguration(true);
//        stepConfigurationPage.selectStatuses(Arrays.asList("New", "Confirmed"));
//        stepConfigurationPage.markInitialState("New");
//        stepConfigurationPage.markAllCheckboxesForStatus("New");
//        stepConfigurationPage.markAllCheckboxesForStatus("Confirmed");
//
//        System.out.println("Step 2 Manager approval added and svaed successfully");
//
//
//        stepConfigurationPage.saveConfiguration();
//
//    }
//}
//
//
