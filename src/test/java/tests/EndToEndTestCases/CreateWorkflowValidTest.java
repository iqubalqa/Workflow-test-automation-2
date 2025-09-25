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

public class CreateWorkflowValidTest extends BaseTest {
    @BeforeMethod
    public void setUpTest(Method method){
        WaitUtils.ReportManager.createTest(method.getName());
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login("1Talent.hr@1rivet.com", "1TalentHR");
        Assert.assertTrue(loginPage.verifyLoginSuccess(), "Login failed, dashboard not open");

    }

    @Test
    public void testCreateWorkflowValidTestData(){
        DashboardPage dashboardPage = new DashboardPage(driver);
        dashboardPage.ClickWorkflows();

        WorkflowsPage workflowsPage = new WorkflowsPage(driver);
        Assert.assertTrue(workflowsPage.verifyWorkflowsPageLoaded(), "Workflow page not loaded");
        workflowsPage.createWorkflow("Leave Application Process_valid", "workflow des_valid", List.of("Asset Allocation Process"));
        WaitUtils.ReportManager.getTest().info("Workflow created successfully");

        Assert.assertTrue(workflowsPage.verifyWorkflowExists("Leave Application Process_valid"), "Workflow not created with valid data");
        WaitUtils.ReportManager.getTest().info("Workflow created with valid data");

    }

}
