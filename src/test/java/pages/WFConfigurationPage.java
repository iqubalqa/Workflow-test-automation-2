package pages;

import base.BaseTest;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.Wait;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.WaitUtils;

import java.time.Duration;
import java.util.List;

public class WFConfigurationPage {

    private final WebDriver driver;
    private final WaitUtils wait;
    // Locators
//    private By ellipsisBtn = By.xpath("//svg[contains(@class,'tabler-icon-dots-vertical')]");
    private By plusButton = By.xpath("//*[name()='svg' and contains(@class,'tabler-icon-plus')]");
    private By stepButton = By.xpath("//span[contains(@class, 'mantine-Button-label') and text()='Add Step']");
    private By stepTitle = By.xpath("//input[@placeholder='Enter Title']");
    private By stepDesc = By.xpath("//textarea[@placeholder='Enter Description']");
    private By approvalConditionInput = By.xpath("//input[@placeholder='Select Approval Condition']");
    private By saveButton = By.xpath("//button[.//span[text()='Save']]");
    private By assigneeInput = By.xpath("//input[@placeholder='Select Assignee(s)']");

    public WFConfigurationPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WaitUtils(driver);
    }


//    public void openAddStep() {
//        By addStepButton = By.xpath("//button[normalize-space()='Add Step']");
//        wait.waitForClickability(addStepButton).click();
//        wait.clickWhenReady(plusButton);
//        wait.clickWhenReady(stepButton);

    public void waitForConfigPageToLoad() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(plusButton));
    }

    public void openAddStep() {
        WebElement plusBtn = wait.waitForClickability(plusButton);
        plusBtn.click();

        WebElement addStepBtn = wait.waitForClickability(stepButton);
        addStepBtn.click();

        wait.waitForVisibility(stepTitle);
    }

    public void AddStep() {
        WebElement plusBtn = wait.waitForClickability(plusButton);
        plusBtn.click();
    }
//
//    WebElement addStepBtn = wait.waitForClickability(stepButton);
//    addStepBtn.click();
//
//    wait.waitForVisibility(stepTitle);

//    public void addStep(String stepName, String description, String approvalType, List<String> approvers) {
//        // Enter Step Name
//        By stepNameLocator = By.xpath("//input[@name='stepName']");
//        wait.waitForVisibility(stepNameLocator).sendKeys(stepName);
//
//        // Enter Description
//        By descLocator = By.xpath("//textarea[@name='description']");
//        driver.findElement(descLocator).sendKeys(description);
//
//        // Select Approval Type
//        By approvalDropdown = By.xpath("//select[@name='approvalType']");
//        new Select(driver.findElement(approvalDropdown)).selectByVisibleText(approvalType);
//
//        // Select Approvers
//        for (String approver : approvers) {
//            By approverOption = By.xpath("//li[normalize-space()='" + approver + "']");
//            driver.findElement(approverOption).click();
//        }
//
//        // Save Step
//        By saveBtn = By.xpath("//button[normalize-space()='Save']");
//        wait.waitForClickability(saveBtn).click();
//    }
//
//
//    public void addAssignee(String assigneeName) {
//        WebElement input = wait.waitForClickability(assigneeInput);
//        input.click();
//        input.clear();
//        input.sendKeys(assigneeName);
//
//        By suggestion = By.xpath("//div[@role='option']//span[normalize-space(text())=" + quoteXpath(assigneeName) + "] | //p[contains(@class,'mantine-Text-root') and normalize-space(text())=" + quoteXpath(assigneeName) + "]");
//        WebElement option = wait.waitForClickability(suggestion);
//
//        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", option);
//        try {
//            option.click();
//        } catch (WebDriverException e) {
//            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", option);
//        }
//    }
//
//    public void clickSaveButton() {
//        wait.clickWhenReady(saveButton);
//    }

    public void addStep(String stepName, String description, String approvalCondition, List<String> assignees) {
        // --- Enter Title ---
        By titleLocator = By.xpath("//input[@placeholder='Enter Title']");
        WebElement stepTitle = wait.waitForVisibility(titleLocator);
        stepTitle.clear();
        stepTitle.sendKeys(stepName);

        // --- Enter Description ---
        By descLocator = By.xpath("//textarea[@placeholder='Enter Description']");
        WebElement stepDesc = wait.waitForVisibility(descLocator);
        stepDesc.clear();
        stepDesc.sendKeys(description);

        // --- Select Approval Condition ---
        By approvalDropdown = By.xpath("//input[@placeholder='Select Approval Condition']");
        WebElement approvalConditionInput = wait.waitForClickability(approvalDropdown);
        approvalConditionInput.click();

        // Select the option dynamically
        By optionLocator = By.xpath("//div[@role='option']//span[normalize-space()='" + approvalCondition + "']"
                + " | //p[normalize-space()='" + approvalCondition + "']");
        WebElement option = wait.waitForClickability(optionLocator);
        option.click();

        // --- Select Assignees ---
        By assigneeInputLocator = By.xpath("//input[@placeholder='Select Assignee(s)']");
        WebElement assigneeInput = wait.waitForClickability(assigneeInputLocator);

        for (String assignee : assignees) {
            assigneeInput.click();
            assigneeInput.clear();
            assigneeInput.sendKeys(assignee);

            By assigneeOption = By.xpath("//div[@role='option']//span[normalize-space()='" + assignee + "']"
                    + " | //p[normalize-space()='" + assignee + "']");
            WebElement assigneeOptionElement = wait.waitForClickability(assigneeOption);
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", assigneeOptionElement);
            assigneeOptionElement.click();
        }

        // --- Save Step ---
        By saveBtn = By.xpath("//button[.//span[text()='Save']]");
        WebElement saveButton = wait.waitForClickability(saveBtn);

        if (!saveButton.isEnabled()) {
            throw new RuntimeException("Save button is disabled! Check if all required fields are filled.");
        }

        saveButton.click();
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

