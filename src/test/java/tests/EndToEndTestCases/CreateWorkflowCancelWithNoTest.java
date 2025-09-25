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

public class CreateWorkflowCancelWithNoTest extends BaseTest {
    @BeforeMethod
    public void setupTest(Method method){
        WaitUtils.ReportManager.createTest(method.getName());
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login("1Talent.hr@1rivet.com", "1TalentHR");
        Assert.assertTrue(loginPage.verifyLoginSuccess(), "login failed, Dashboard not open");
    }
    @Test
    public void testCreateWorkflowCancelWithNo(){
        // Navigate to workflows page
        DashboardPage dashboardPage = new DashboardPage(driver);
        Assert.assertTrue(dashboardPage.isDashboardLoaded(), "Dashboard not loaded");
        dashboardPage.ClickWorkflows();

        WorkflowsPage workflowsPage = new WorkflowsPage(driver);
        Assert.assertTrue(workflowsPage.verifyWorkflowsPageLoaded(), "Workflow page not loaded");

        // Start creating a workflow
        String workflowName = "Test Workflow Cancel No";
        workflowsPage.startCreateWorkflow("workflowNamew with No", "Test Description", List.of("Asset Allocation Process"));
        workflowsPage.cancelWorkflowWithNo();

      Assert.assertTrue(workflowsPage.isWorkflowModalOpen(), "Workflow creation modal should remain open after clicking No on cancel confirmation");
    }

}
