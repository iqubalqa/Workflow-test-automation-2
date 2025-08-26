package tests;
import base.BaseTest;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.DashboardPage;
import pages.LoginPage;
import pages.WorkflowsPage;
import utils.WaitUtils;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

import static org.bouncycastle.asn1.x500.style.BCStyle.L;

public class CreateWorkflow extends BaseTest {
    @BeforeMethod
    public void setupTest(Method method){

        //automatically create Extent test per test cases
        WaitUtils.ReportManager.createTest(method.getName());
        // Make sure we always start frm dashboard for each test
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login("1Talent.hr@1rivet.com", "1TalentHR");
        Assert.assertTrue(new LoginPage(driver).verifyLoginSuccess(), "Login failed, Dashboard not open");
    }

    /**
     * Test 1 - Positive
     * Validate Admin can navigate to workflow listing screen
     */
@Test
public void testNavigateToWorkflowListing() {
//    LoginPage loginPage = new LoginPage(driver);
//    loginPage.login("1Talent.hr@1rivet.com", "1TalentHR");
//    Assert.assertTrue(loginPage.verifyLoginSuccess(), "Login failed, Dashboard not open");

//    DashboardPage dashboardPage = new DashboardPage(driver);
//    dashboardPage.ClickWorkflows();
//    WaitUtils.ReportManager.getTest().info("Logged in successfully");
    DashboardPage dashboardPage = new DashboardPage(driver);
    dashboardPage.ClickWorkflows();

    WorkflowsPage workflowsPage = new WorkflowsPage(driver);
    Assert.assertTrue(workflowsPage.verifyWorkflowsPageLoaded(),
            "Workflows page not loaded!");
    WaitUtils.ReportManager.getTest().info("Navigation success to Workflows");
}

    /**
     * Test 2 - Positive
     * Validate Admin can create workflow with valid data
     */
//
    @Test
    public void testCreateWorkflowWithValidData() {
        DashboardPage dashboardPage = new DashboardPage(driver);
        dashboardPage.ClickWorkflows();

        WorkflowsPage workflowsPage = new WorkflowsPage(driver);
        Assert.assertTrue(workflowsPage.verifyWorkflowsPageLoaded(),
                "Workflows page not loaded!");

        workflowsPage.createWorkflow("Loan Application_Valid", "Valid workflow description", List.of("Asset Allocation Process"));
        WaitUtils.ReportManager.getTest().info("Workflow created successfully");

        Assert.assertTrue(workflowsPage.verifyWorkflowExists("Loan Application_Valid"), "Workflow not created with valid data");
        WaitUtils.ReportManager.getTest().info("Workflow created");

    }

    /**
     * Test 3 - Negative
     * Validate Admin can not create workflow with invalid data
     */
    @Test
//    public void testCreateWorkflowWithInvalidData() {
//        WorkflowsPage workflowsPage = new WorkflowsPage(driver);
//        workflowsPage.createWorkflow("", "", List.of()); // invalid: empty name & desc
//
//        // Validate error message is shown
//        Assert.assertTrue(workflowsPage.verifyErrorMessageShown(), "Expected error message for invalid workflow data not shown");
//        WaitUtils.ReportManager.getTest().pass("Error Messgae for invalid workflow creation");
    public void testCreateWorkflowWithInvalidData(){
        DashboardPage dashboardPage = new DashboardPage(driver);
        dashboardPage.ClickWorkflows();

        WorkflowsPage workflowsPage = new WorkflowsPage(driver);
        Assert.assertTrue(workflowsPage.verifyWorkflowsPageLoaded(),
                "Workflows page not loaded!");


        workflowsPage.createWorkflow("", "", List.of());   // invalid data
        // validate save button should be disbaled
        Assert.assertFalse(workflowsPage.isSaveButtonEnabled(), "Save button shoudl be disabled when workflow Name are blank");
        WaitUtils.ReportManager.getTest().info("Save button correctly working for invalid data");
    }
    /**
     * Test 4 - Negative
     * validate cancel button while creating workflow
     */

   @Test
    public void testCreateWorkflowWithCancel() {
       DashboardPage dashboardPage = new DashboardPage(driver);
       dashboardPage.ClickWorkflows();
       WaitUtils.ReportManager.getTest().info("Navigated to workflows page");

       WorkflowsPage workflowsPage = new WorkflowsPage(driver);
       Assert.assertTrue(workflowsPage.verifyWorkflowsPageLoaded(),
               "Workflows page not loaded!");
       WaitUtils.ReportManager.getTest().info("workflow page loaded successfully");

       workflowsPage.startCreateWorkflow("Loan Application_Cancel", "Desc Cancel Test", List.of("Asset Allocation Process"));
       WaitUtils.ReportManager.getTest().info("workflow details entered");
       workflowsPage.cancelWorkflowCreation();

//        // Validate that workflow is NOT created
        Assert.assertFalse(workflowsPage.verifyWorkflowExists("Loan Application_Cancel"), "Workflow should not be created when Cancel button clicked");
        WaitUtils.ReportManager.getTest().pass("cancel button working properly, workflow not created");
   }
}


