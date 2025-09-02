package tests;

import base.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.annotations.Test;
import pages.DashboardPage;
import pages.LoginPage;
import pages.WFConfigurationPage;
import pages.WorkflowsPage;

import java.lang.module.Configuration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class EditConfigurationTest extends BaseTest {

    @Test
    public void testEditWorkflow_AddStep() {
        // Previous login and navigation code...
        // Login steps if BaseTest does not have handle Login
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login("1talent.hr@1rivet.com", "1TalentHR");

        // Wait for dashboard to load
        DashboardPage dashboardPage = new DashboardPage(driver);
        dashboardPage.ClickWorkflows();
        dashboardPage.waiForDashboardToLoad();

        WorkflowsPage workflowsPage = new WorkflowsPage(driver);
        workflowsPage.verifyWorkflowsPageLoaded();
        workflowsPage.setEditConfigurationMenuItem("Loan Application4");

        WFConfigurationPage wfConfigurationPage = new WFConfigurationPage(driver);
//      wfConfigurationPage.openAddStep("Loan Application4");
        wfConfigurationPage.waitForConfigPageToLoad();
        List<WebElement> rows = driver.findElements(By.xpath("//table//tr"));
        for (WebElement r: rows) System.out.println("ROW: " + r.getText());


        wfConfigurationPage.addStep("Manager Approval",
                "Approal From manager required",
                "Any",
                Arrays.asList("Arshad Iqubal", "Rohan Patel"));
//        wfConfigurationPage.ClickSaveButton();
    }
}
