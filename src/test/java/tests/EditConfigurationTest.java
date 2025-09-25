package tests;

import base.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.annotations.Test;
import pages.*;

import java.util.*;

public class EditConfigurationTest extends BaseTest {

    @Test
    public void testEditWorkflow_AddStep() {

        // Login steps if BaseTest does not have handle Login
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login("1talent.hr@1rivet.com", "1TalentHR");


        // Wait for dashboard to load
        DashboardPage dashboardPage = new DashboardPage(driver);
        dashboardPage.ClickWorkflows();

        WorkflowsPage workflowsPage = new WorkflowsPage(driver);
        workflowsPage.verifyWorkflowsPageLoaded();
        List<WebElement> workflows = driver.findElements(By.xpath("//table//tr/td[0]"));
        for (WebElement wf : workflows) {
            System.out.println("Workflow: " + wf.getText());
        }
//        workflowsPage.getTopWorkflowName();
//        workflowsPage.setEditConfigurationMenuItem("Loan Application4");
        // get the top workflow name from the list
        String topWorkflowName = workflowsPage.getTopWorkflowName();
        // pass it for edit
        workflowsPage.setEditConfigurationMenuItem(topWorkflowName);


        WFConfigurationPage wfConfigurationPage = new WFConfigurationPage(driver);
//      wfConfigurationPage.openAddStep("Loan Application4");
        wfConfigurationPage.waitForConfigPageToLoad();
        List<WebElement> rows = driver.findElements(By.xpath("//table//tr"));
        for (WebElement r : rows) System.out.println("ROW: " + r.getText());

        wfConfigurationPage.waitForConfigPageToLoad();
//        wfConfigurationPage.addStep();
        wfConfigurationPage.openAddStep();


        wfConfigurationPage.addStep("HR Approval",
                "Approval From HR required",
                "Any",
                Arrays.asList("Arshad Iqubal", "Rohan Patel"));

//        wfConfigurationPage.ClickSaveButton();

//    stepConfigurationPage flow
        StepConfigurationPage stepConfigurationPage = new StepConfigurationPage(driver);
        stepConfigurationPage.confirmStepConfiguration(true);
        stepConfigurationPage.selectStatuses(Arrays.asList("In Progress", "Completed"));

        stepConfigurationPage.markInitialState("In Progress");


        // Add Transition
        stepConfigurationPage.markTransitionState("In Progress");
        stepConfigurationPage.markTransitionState("Approved");

        // Expand and click checkboxes
        stepConfigurationPage.markTransitionsForStatus("In Progress", Arrays.asList("2", "19"));
        stepConfigurationPage.markTransitionsForStatus("Completed", Arrays.asList("19"));
//        stepConfigurationPage.addTransition("In-Progress", "Completed");
        stepConfigurationPage.saveConfiguration();
        System.out.println("Step configuration completed and saved successfully.");


//        public void confirmStepConfiguration(){
//            confirmStepConfiguration(true);
//            Map<String, List<String>> statusConfig = new HashMap<>();
//            statusConfig.put("Completed", Arrays.asList("Remarks required"));
//            statusConfig.put("Pending", Arrays.asList("Initial State"));
//            StepConfigurationPage stepConfigPage = new StepConfigurationPage(driver);
//            stepConfigPage.addStatusesWithConfigs(statusConfig);

    }
}


