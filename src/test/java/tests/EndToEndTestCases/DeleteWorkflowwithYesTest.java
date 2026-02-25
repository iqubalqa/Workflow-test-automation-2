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

public class DeleteWorkflowwithYesTest extends BaseTest {

    @BeforeMethod
    public void setUpTest(Method method) {
        WaitUtils.ReportManager.createTest(method.getName());
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login("1Talent.hr@1rivet.com", "1TalentHR");
        Assert.assertTrue(loginPage.verifyLoginSuccess(), "Login failed, dashboard not open");
    }

    @Test
    public void testDeleteWorkflow() {
        DashboardPage dashboardPage = new DashboardPage(driver);
        dashboardPage.ClickWorkflows();

        WorkflowsPage workflowsPage = new WorkflowsPage(driver);
        Assert.assertTrue(workflowsPage.verifyWorkflowsPageLoaded(), "Workflow page not loaded");

        // Calling the deleteWorkflow method
        String workflowToDelete = "Leave Application Process_valid";
        System.out.println("Attempting to delete workflow: " + workflowToDelete);
        workflowsPage.deleteWorkflow(workflowToDelete);

        // Verification that it's gone
        WaitUtils.ReportManager.getTest().info("Workflow deletion initiated for: " + workflowToDelete);
        Assert.assertFalse(workflowsPage.verifyWorkflowExists(workflowToDelete),
                "Workflow should be deleted but still exists");
        WaitUtils.ReportManager.getTest().pass("Workflow successfully deleted");
        System.out.println("Verify: Workflow '" + workflowToDelete + "' successfully deleted.");
    }
}
