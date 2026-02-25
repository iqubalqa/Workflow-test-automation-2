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

public class CreateParallelWFwithYesTest extends BaseTest {
    @BeforeMethod
    public void setUpTest(Method method) {
        WaitUtils.ReportManager.createTest(method.getName());
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login("1Talent.hr@1rivet.com", "1TalentHR");
        Assert.assertTrue(loginPage.verifyLoginSuccess(), "Login failed, dashboard not open");

    }

    @Test
    public void testCreateParallelWorkflowwithYes() throws InterruptedException {
        DashboardPage dashboardPage = new DashboardPage(driver);
        dashboardPage.ClickWorkflows();

        WorkflowsPage workflowsPage = new WorkflowsPage(driver);
        Assert.assertTrue(workflowsPage.verifyWorkflowsPageLoaded(), "Workflow page not loaded");
        // Ensure unique name to avoid conflicts if previous run failed
        String wfName = "Parallel_WF_" + System.currentTimeMillis();
        workflowsPage.createParallelWorkflow(wfName, "Parallel workflow des_valid",
                List.of("Asset Allocation Process"));
        WaitUtils.ReportManager.getTest().info("Workflow created successfully: " + wfName);

        // Verify we call the Parallel Config Page
        pages.WFConfigurationParallelPage parallelConfigPage = new pages.WFConfigurationParallelPage(driver);
        parallelConfigPage.waitForConfigPageToLoad();
        WaitUtils.ReportManager.getTest().info("Parallel Configuration Page loaded");

        // Add 6 Steps
        parallelConfigPage.create6ParallelSteps();
        WaitUtils.ReportManager.getTest().info("6 Parallel Steps Configured");

        // Publish
        parallelConfigPage.clickPublishButton();
        WaitUtils.ReportManager.getTest().info("Workflow Published");

        // Navigate back to Workflows list to verify existence
        dashboardPage.ClickWorkflows();
        Assert.assertTrue(workflowsPage.verifyWorkflowsPageLoaded(), "Workflow page not loaded after return");

        Assert.assertTrue(workflowsPage.verifyWorkflowExists(wfName),
                "Workflow not created with valid data");
        WaitUtils.ReportManager.getTest().info("Workflow verified in list");
    }

}
