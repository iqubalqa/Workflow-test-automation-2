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

public class CreateWorkflowInvalidTest extends BaseTest {

    @BeforeMethod
    public void setupTest(Method method){
        WaitUtils.ReportManager.createTest(method.getName());
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login("1Talent.hr@1rivet.com", "1TalentHR");
        Assert.assertTrue(loginPage.verifyLoginSuccess(), "Login failed, Dashboard not open");
    }

    @Test
    public void testCreateWorkflowWithInvalidData(){
        DashboardPage dashboardPage = new DashboardPage(driver);
        dashboardPage.ClickWorkflows();
        WorkflowsPage workflowsPage = new WorkflowsPage(driver);
        Assert.assertTrue(workflowsPage.verifyWorkflowsPageLoaded(), "Workflow page not loaded");

        workflowsPage.createWorkflow("", "", List.of());   // invalid data
        Assert.assertFalse(workflowsPage.isSaveButtonEnabled(), "Save button should be disabled until enter name");
        WaitUtils.ReportManager.getTest().info("Save button correctly disbaled for invalid data");
    }
    
}
