package tests;

import base.BaseTest;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import pages.LoginPage;
import pages.WFConfigurationPage;
import pages.WorkflowsPage;

import java.lang.module.Configuration;
import java.util.ArrayList;
import java.util.Arrays;

public class EditConfigurationTest extends BaseTest {

//    private WebDriver driver;
    private WorkflowsPage workflowsPage;
    private WFConfigurationPage configurationPage;

//    @BeforeClass
//    public void setUpEditConfigTest() {
//        driver = new ChromeDriver();
//        driver.manage().window().maximize();
//        driver.get("https://zealous-island-08ebc9d00.2.azurestaticapps.net/workflows/configurations/WF1R082500010");
//
//
//        // Login steps here
//
//        workflowsPage = new WorkflowsPage(driver);
//        configurationPage = new WFConfigurationPage(driver);
//
//    }
    @Test
    public void testEditWorkflow_AddStep() {
        // Previous login and navigation code...
        // Login steps if BaseTest does not have handle Login
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login("1talent.hr@1rivet.com", "1TalentHR");

        WorkflowsPage workflowsPage1 = new WorkflowsPage(driver);
        workflowsPage1.editWorkflowConfiguration("Onboarding Process");

        WFConfigurationPage wfConfigurationPage = new WFConfigurationPage(driver);
//      workflowsPage.clickEditForWFConfig("Onboarding Process");

        wfConfigurationPage.addStep("Manager Approval",
                "Approal From manager required",
                "Any",
                Arrays.asList("Arshad Iqubal", "Rohan Patel"));
        wfConfigurationPage.saveButton();


        // Optionally assert that the step is added successfully

//    WFConfigurationPage configurationPage = new WFConfigurationPage(driver);
    }
}
