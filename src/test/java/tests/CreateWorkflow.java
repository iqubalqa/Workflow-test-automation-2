package tests;
import base.BaseTest;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.annotations.Test;
import pages.DashboardPage;
import pages.LoginPage;
import pages.WorkflowsPage;

import java.util.Arrays;
import java.util.List;

public class CreateWorkflow extends BaseTest {

    @Test

    public void CreateWorkflows() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login("1Talent.hr@1rivet.com", "1TalentHR");
        Assert.assertTrue(loginPage.verifyLoginSuccess(), "dashboard fail or not open");

        DashboardPage dashboardPage = new DashboardPage(driver);
        dashboardPage.ClickWorkflows();

        WorkflowsPage workflowsPage = new WorkflowsPage(driver);
        workflowsPage.createWorkflow("Loan Application3", "test");


        List<String> processesToSelect = Arrays.asList(
                "Candidate Onboarding Process"


        );
        workflowsPage.selectAssociatedProcesses(processesToSelect);

        System.out.println("Typing Process :" + processesToSelect);

        workflowsPage.ClickSaveButton();
        workflowsPage.selectAssociatedProcesses(processesToSelect);
    }
        }

