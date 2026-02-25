package tests.EndToEndTestCases;

import base.BaseTest;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.DashboardPage;
import pages.LoginPage;
import pages.WFConfigurationParallelPage;
import pages.WorkflowsPage;
import utils.WaitUtils;

import java.util.List;

public class ConfigureParallelStepsTest extends BaseTest {

    @Test
    public void testConfigureParallelSteps() throws InterruptedException {
        // 1. Login
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login("1talent.hr@1rivet.com", "1TalentHR");
        // loginPage.login("admin", "pwd"); // Assuming generic login works or use
        // specific credentials if needed
        // Note: Previous tests used "1Talent.hr@1rivet.com", "1TalentHR". Using that
        // for consistency if "admin" fails.
        // But BaseTest might handle login. Let's use explicit login to be safe as per
        // other tests.
        // Actually, let's use the credentials from CreateParallelWFwithYesTest

        // 2. Navigate to Workflows
        DashboardPage dashboardPage = new DashboardPage(driver);
        dashboardPage.ClickWorkflows();

        WorkflowsPage workflowsPage = new WorkflowsPage(driver);
        Assert.assertTrue(workflowsPage.verifyWorkflowsPageLoaded(), "Workflows page not loaded!");

        // 3. Create Parallel Workflow (to ensure it exists for the test)
        String wfName = "Parallel_Steps_Test_" + System.currentTimeMillis();
        workflowsPage.createParallelWorkflow(wfName, "Testing 6 parallel steps", List.of("Asset Allocation Process"));
        WaitUtils.ReportManager.getTest().info("Parallel Workflow created: " + wfName);

        // 4. Navigate back to Listing (Create usually lands on list or config? Logic
        // varies).
        // createParallelWorkflow calls createWorkflow calls clickSaveButton.
        // WF creation usually closes modal and stays on list.
        // If it stays on list, we can proceed.
        // Let's ensure we are on the list.
        dashboardPage.ClickWorkflows();

        // 5. Click Ellipsis -> Edit Configuration
        WaitUtils.ReportManager.getTest().info("Navigating to Edit Configuration for: " + wfName);
        workflowsPage.setEditConfigurationMenuItem(wfName);

        // 6. Initialize Parallel Configuration Page
        WFConfigurationParallelPage parallelConfigPage = new WFConfigurationParallelPage(driver);
        parallelConfigPage.waitForConfigPageToLoad();
        WaitUtils.ReportManager.getTest().info("Parallel Configuration Page loaded");

        // 7. Add 6 Parallel Steps
        parallelConfigPage.create6ParallelSteps();
        WaitUtils.ReportManager.getTest().pass("Added 6 parallel steps successfully.");

        // 8. Publish (Optional, but good verification)
        parallelConfigPage.clickPublishButton();
        WaitUtils.ReportManager.getTest().info("Workflow published.");
    }
}
