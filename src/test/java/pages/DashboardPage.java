package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import utils.WaitUtils;

public class DashboardPage {

    private final WebDriver driver;
    private WaitUtils wait;

    // -----------Constructor-------
    private By dashboardTitle = By.xpath("//p[normalize-space()='Dashboard']");

    public DashboardPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WaitUtils(driver);
    }

    public void waiForDashboardToLoad() {
        wait.waitForVisibility(dashboardTitle);
    }

    //-------Locator for workflow button--------
    private By WorkflowsButton = By.xpath("//p[@class='mantine-focus-auto m_b6d8b162 mantine-Text-root' and text()= 'Workflows']");

    //------------Action method---------------

    public void ClickWorkflows() {
        wait.clickWhenReady(WorkflowsButton);
    }

    public boolean isDashboardLoaded() {
        try {
            WebElement dashboardElement = wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//p[normalize-space()='Dashboard']")));
            return dashboardElement.isDisplayed();
        } catch (Exception a) {
            return false;
        }
    }
}




