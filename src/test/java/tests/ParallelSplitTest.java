package tests;

import base.BaseTest;
import org.testng.annotations.Test;

import pages.LoginPage;
import pages.DashboardPage;
import pages.WorkflowsPage;
import pages.WFConfigurationParallelPage;
import utils.WaitUtils;
import java.util.Arrays;
import java.util.List;

public class ParallelSplitTest extends BaseTest {

    @Test
    public void testAddParallelSplit() throws InterruptedException {
        WaitUtils.ReportManager.createTest("testAddParallelSplit");

        try {
            // 1. Login
            LoginPage loginPage = new LoginPage(driver);
            loginPage.login("arshad.iqubal@1rivet.com", "Professional@2AS");

            // 2. Navigate to Workflows
            DashboardPage dashboardPage = new DashboardPage(driver);
            dashboardPage.ClickWorkflows();

            WorkflowsPage workflowsPage = new WorkflowsPage(driver);
            String wfName = workflowsPage.getTopWorkflowName();
            workflowsPage.setEditConfigurationMenuItem(wfName);

            // 3. Configure Parallel Split
            WFConfigurationParallelPage parallelConfigPage = new WFConfigurationParallelPage(driver);
            parallelConfigPage.waitForConfigPageToLoad();

            String fromStep = "Par_Step_1";
            List<String> triggerStatuses = Arrays.asList("In Progress");
            // triggerStatuses("In Progress");
            List<String> nextSteps = Arrays.asList("Par_Step_2", "Par_Step_3");

            parallelConfigPage.addParallelSplit(fromStep, triggerStatuses, nextSteps);

            WaitUtils.ReportManager.getTest().pass("Parallel split configured successfully");

        } catch (Exception e) {
            WaitUtils.ReportManager.getTest().fail("Test Failed: " + e.getMessage());
            throw e;
        }
    }
}
