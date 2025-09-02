package tests.EndToEndTestCases;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.DashboardPage;
import pages.LoginPage;
import pages.WorkflowsPage;
import utils.WaitUtils;

import java.lang.reflect.Method;
import java.util.List;

public class CreateWorkflowCancelWithYesTest extends BaseTest {

    @BeforeMethod
    public void setupTest(Method method){
        WaitUtils.ReportManager.createTest(method.getName());
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login("1Talent.hr@1rivet.com", "1TalentHR");
        Assert.assertTrue(loginPage.verifyLoginSuccess(), "login failed, Dashboard not open");
    }

    @Test

    public void testCancelWorkflowWithYes(){
        DashboardPage dashboardPage = new DashboardPage(driver);
        Assert.assertTrue(dashboardPage.isDashboardLoaded(), "dashboard not loaded after login");
        dashboardPage.ClickWorkflows();
        WaitUtils.ReportManager.getTest().info("navigated to workflows");

        WorkflowsPage workflowsPage = new WorkflowsPage(driver);
        Assert.assertTrue(workflowsPage.verifyWorkflowsPageLoaded(), "Workflow page not loaded");
        WaitUtils.ReportManager.getTest().info("workflow page loaded successfully");

        // Start workflow creation but cancel instead of saving
        String workflowName = "Loan Application_cancel";
        workflowsPage.startCreateWorkflow("Loan Application_cancel", "Desc_cancel_test", List.of("Asset Allocation Process"));
        WaitUtils.ReportManager.getTest().info("Workflow details entered");

        workflowsPage.cancelWorkflowWithYes();
        WaitUtils.ReportManager.getTest().info("Clicked cancel button");

        // Validate that workflow is NOT created
        boolean exists = workflowsPage.verifyWorkflowExists(workflowName);
        Assert.assertFalse(exists, "Workflow should not be created when Cancel button is clicked");
        WaitUtils.ReportManager.getTest().pass("Cancel button works properly, workflow not created");


    }

}
