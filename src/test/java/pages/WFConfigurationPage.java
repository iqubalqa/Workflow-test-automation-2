package pages;

import base.BaseTest;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Wait;
import utils.WaitUtils;

import java.util.List;

public class WFConfigurationPage extends BaseTest {

    private final WebDriver driver;
    private final WaitUtils wait;

    public WFConfigurationPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WaitUtils(driver);
    }


    // Locators
//    private By ellipsisBtn = By.xpath("//svg[contains(@class,'tabler-icon-dots-vertical')]");
    private By plusButton = By.xpath("//svg[contains(@class, 'tabler-icon-plus')]");
    private By stepButton = By.xpath("//span[contains(@class, 'mantine-Button-label') and text()='Add Step']");
    private By stepTitle = By.xpath("//input[@placeholder='Enter Title' and @data-path='name']");
    private By stepDesc = By.xpath("//textarea[@placeholder='Enter Description' and @data-path='description']");
    private By approvalConditionInput = By.xpath("//input[@placeholder='Select Approval Condition' and @data-path='assignmentPolicy']");
    private By saveButton = By.xpath("//span[contains(@class, 'mantine-Button-label') and text()='Save']");
    private By assigneeInput = By.xpath("//input[@placeholder='Select Assignee(s)']");



    public void openAddStep() {
        wait.clickWhenReady(plusButton);
        wait.clickWhenReady(stepButton);
    }
    public void waitForConfigPageToLoad(){
        wait.waitForVisibility(By.xpath("//div[contains(text(), 'Edit Configuration')]"));
    }

    public void addStep(String title, String description, String approvalCondition, List<String> assignees) {
        openAddStep();

        wait.sendKeysWhenReady(stepTitle, title);
        wait.sendKeysWhenReady(stepDesc, description);

        // Select approval condition
        wait.clickWhenReady(approvalConditionInput);
        By condOption = By.xpath("//div[@role='option']//span[normalize-space(text())=" + quoteXpath(approvalCondition) + "]");
        wait.clickWhenReady(condOption);

        // Add assignees (type and select)
        for (String assignee : assignees) {
            addAssignee(assignee);
        }
        // click save (step modal)
        wait.clickWhenReady(saveButton);
    }

    public void addAssignee(String assigneeName) {
        WebElement input = wait.waitForClickability(assigneeInput);
        input.click();
        input.clear();
        input.sendKeys(assigneeName);

        By suggestion = By.xpath("//div[@role='option']//span[normalize-space(text())=" + quoteXpath(assigneeName) + "] | //p[contains(@class,'mantine-Text-root') and normalize-space(text())=" + quoteXpath(assigneeName) + "]");
        WebElement option = wait.waitForClickability(suggestion);

        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", option);
        try {
            option.click();
        } catch (WebDriverException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", option);
        }
    }

    public void clickSaveButton() {
        wait.clickWhenReady(saveButton);
    }

    private String quoteXpath(String text) {
        if (!text.contains("'")) return "'" + text + "'";
        if (!text.contains("\"")) return "\"" + text + "\"";
        String[] parts = text.split("'");
        StringBuilder sb = new StringBuilder("concat(");
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) sb.append(", \"'\", ");
            sb.append("'").append(parts[i]).append("'");
        }
        sb.append(")");
        return sb.toString();
    }
}

