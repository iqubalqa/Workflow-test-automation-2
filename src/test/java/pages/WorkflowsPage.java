package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.WaitUtils;

import java.time.Duration;
import java.util.List;

public class WorkflowsPage {

    private final WebDriver driver;
    private final WaitUtils wait;

    // Locators
    private final By createWorkflowButton = By
            .xpath("//span[contains(@class,'mantine-Button-label') and normalize-space()='Create Workflow']");
    private final By nameInput = By.xpath("//input[@placeholder='Enter Name' or contains(@placeholder,'Enter Name')]");
    private final By descriptionInput = By
            .xpath("//textarea[@placeholder='Enter Description' or contains(@placeholder,'Enter Description')]");
    private final By sequentialRadio = By.xpath("//div[@role='radiogroup']//span[normalize-space()='Sequential']");
    private final By saveButton = By
            .xpath("//span[contains(@class,'mantine-Button-label') and normalize-space()='Save']");
    private final By associatedProcessesInput = By
            .xpath("//input[contains(@placeholder,'Select Processes') or contains(@class,'mantine-Select-input')]");

    public WorkflowsPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WaitUtils(driver);
    }

    // Ensure workflows page is loaded
    public boolean verifyWorkflowsPageLoaded() {
        return wait.waitForVisibility(createWorkflowButton).isDisplayed();
    }

    // Create workflow (happy path)
    public void createWorkflow(String name, String description, List<String> associatedProcesses) {
        wait.clickWhenReady(createWorkflowButton);
        wait.sendKeysWhenReady(nameInput, name);
        wait.sendKeysWhenReady(descriptionInput, description);
        wait.clickWhenReady(sequentialRadio);

        if (associatedProcesses != null && !associatedProcesses.isEmpty()) {
            selectAssociatedProcesses(associatedProcesses);
        }

        clickSaveButton();
    }

    public String getTopWorkflowName() {
        // Pick the first row’s first column
        By firstWorkflowLocator = By.xpath("(//table//tr/td[1])[1]");
        WebElement firstWorkflow = wait.waitForVisibility(firstWorkflowLocator);
        return firstWorkflow.getText().trim();
    }

    // ---------------------------------------------for cancel test class having
    // dome methods with yes or no ---------------------------------

    // Click Cancel and confirm YES on the popup
    public void cancelWorkflowWithYes() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));

        // Click Cancel
        WebElement cancelBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button//span[text()='Cancel']")));
        cancelBtn.click();

        // Confirmation popup → Click Yes
        WebElement confirmYes = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//span[contains(@class,'mantine-Button-label') and normalize-space()='Yes']")));
        confirmYes.click();

        // Wait until modal disappears
        wait.until(ExpectedConditions.invisibilityOfElementLocated(
                By.xpath("//div[contains(@class,'workflow-create-modal')]")));
    }

    // Click Cancel and confirm NO on the popup
    public void cancelWorkflowWithNo() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));

        // Click Cancel button
        WebElement cancelBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(text(),'Cancel')]")));
        cancelBtn.click();

        // Wait for confirmation popup
        WebElement confirmNo = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(text(),'No')]")));
        confirmNo.click();

        // Verify modal is still visible
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//div[contains(@class,'workflow-create-modal')]")));
    }

    public void startCreateWorkflow(String workflowName, String description, List<String> associatedProcesses) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(20));

        // Click "Create Workflow" button
        WebElement createBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.xpath("//button[contains(.,'Create Workflow')]")));
        createBtn.click();

        // Wait for modal (breadcrumb 'Create Workflow' visible)
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//p[text()='Create Workflow']")));

        // Enter workflow name
        WebElement nameField = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//input[@placeholder='Enter Name' and @data-path='name']")));
        nameField.clear();
        nameField.sendKeys(workflowName);

        // Enter description
        WebElement descField = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.xpath("//textarea[@placeholder='Enter Description' and @data-path='description']")));
        descField.clear();
        descField.sendKeys(description);

        // Select associated processes
        if (associatedProcesses != null && !associatedProcesses.isEmpty()) {
            WebElement processDropdown = wait.until(ExpectedConditions.elementToBeClickable(
                    By.xpath("//input[@placeholder='Select Processes']")));
            processDropdown.click();

            for (String process : associatedProcesses) {
                WebElement processOption = wait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//div[contains(@class,'mantine-Select-option')]//span[text()='" + process + "']")));
                processOption.click();
            }
        }
    }

    public boolean isWorkflowModalOpen() {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
            WebElement modal = wait.until(ExpectedConditions.visibilityOfElementLocated(
                    By.xpath("//div[contains(@class,'workflow-create-modal')]")));
            return modal.isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    // ------------------------------------------------------------------------------------------------------------

    // Cancel workflow creation
    public void cancelWorkflowCreation() {
        By cancelBtn = By.xpath("//span[contains(text(),'Cancel')]");
        wait.clickWhenReady(cancelBtn);

        // Wait for modal to disappear
        wait.waitForInvisibility(By.xpath("//div[contains(@class,'workflow-create-modal')]"));
    }

    // Verify workflow exists in table
    public boolean verifyWorkflowExists(String workflowName) {
        try {
            By workflowLocator = By.xpath("//table//tr//td[normalize-space()='" + workflowName + "']");
            return wait.waitForVisibility(workflowLocator).isDisplayed();
        } catch (TimeoutException | NoSuchElementException e) {
            return false;
        }
    }

    // Click Save button
    public void clickSaveButton() {
        wait.clickWhenReady(saveButton);
    }

    // Check Save button state
    public boolean isSaveButtonEnabled() {
        WebElement saveBtn = wait.waitForVisibility(By.xpath("//button[normalize-space()='Save']"));
        return saveBtn.isEnabled();
    }

    // inside WorkflowsPage.java
    // --------------------------------------------------------------------------------------------------------------------------newly
    // added---
    public void setEditConfigurationMenuItem(String workflowName) {
        // Find the workflow row by name
        String rowXpath = "//tr[.//td[normalize-space()='" + workflowName + "']]";
        By rowLocator = By.xpath(rowXpath);
        wait.waitForVisibility(rowLocator);

        // clcik on the action menu (three dots) within that row assuming it's in the
        // 6th column
        By ellipsisLocatorCheck = By.xpath(rowXpath + "/td[7]/div//*[name()='svg']");
        wait.waitForClickability(ellipsisLocatorCheck).click();

        // Click on the "Edit Configuration" menu item
        By editConfigLocator = By
                .xpath("//div[contains(@class,'mantine-Menu-itemLabel') and normalize-space()='Edit Configuration']");
        wait.clickWhenReady(editConfigLocator);
    }

    // String svgXpath = rowXpath + "/td[6]/div//*[name()='svg']";
    // By ellispsisLocator = By.xpath(svgXpath);
    // wait.waitForClickability(ellispsisLocator).click();
    //
    // By editConfigLocator = By.xpath("//div[contains(@class,
    // 'mantine-Menu-itemLabel') and normalize-space()='Edit Configuration']");
    // wait.clickWhenReady(editConfigLocator);
    // WebElement menuItem =
    // driver.findElement(By.xpath("//p[normalize-space(text())='" + workflowName +
    // "']/ancestor::div[contains(@class,'workflow-row')]//button[contains(.,'Edit
    // Configuration')]"));
    // menuItem.click();

    // WebElement row = wait.until(ExpectedConditions.visibilityOfElementLocated(
    // By.xpath("//tr[td[contains(text(),'" + workflowName + "')]]")
    // ));

    // Click on the action menu button inside the row
    // WebElement actionMenu = row.findElement(By.xpath("//*[local-name()='svg' and
    // contains(@class,'tabler-icon') and " +
    // "contains(@class,'tabler-icon-dots-vertical')]"));
    // actionMenu.click();

    // Wait for "Edit Configuration" menu item to be visible
    // WebElement editConfigOption =
    // wait.until(ExpectedConditions.elementToBeClickable(
    // By.xpath("//div[contains(@class,'mantine-Menu-itemLabel') and
    // normalize-space(.)='Edit Configuration']")
    // ));
    //
    // editConfigOption.click();
    // }

    // Select associated processes dynamically
    public void selectAssociatedProcesses(List<String> processNames) {
        for (String processName : processNames) {
            try {
                WebElement input = wait.waitForClickability(associatedProcessesInput);
                input.click();
                input.clear();
                input.sendKeys(processName);

                By optionLocator = By
                        .xpath("//div[@role='option']//span[normalize-space()=" + quoteXpath(processName) + "]");
                WebElement option = wait.waitForClickability(optionLocator);

                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", option);

                try {
                    option.click();
                } catch (WebDriverException e) {
                    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", option);
                }

                // confirm selection visible (chip/tag)
                By selectedTag = By.xpath("//div[contains(@class,'mantine-MultiSelect-value')]//div[normalize-space()="
                        + quoteXpath(processName) + "]");
                wait.waitForVisibility(selectedTag);

                Thread.sleep(200); // small stability pause
            } catch (Exception e) {
                System.err.println("Could not select process: " + processName);
                e.printStackTrace();
            }
        }
    }

    // Safe quoting for Xpath
    private String quoteXpath(String text) {
        if (!text.contains("'")) {
            return "'" + text + "'";
        } else if (!text.contains("\"")) {
            return "\"" + text + "\"";
        } else {
            String[] parts = text.split("'");
            StringBuilder sb = new StringBuilder("concat(");
            for (int i = 0; i < parts.length; i++) {
                if (i > 0)
                    sb.append(", \"'\", ");
                sb.append("'").append(parts[i]).append("'");
            }
            sb.append(")");
            return sb.toString();
        }
    }
}
