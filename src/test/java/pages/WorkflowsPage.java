package pages;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import utils.WaitUtils;

import java.util.List;

public class WorkflowsPage {

    private final WebDriver driver;
    private final WaitUtils wait;

    // Create workflow locators
    private final By createWorkflowButton = By.xpath("//span[contains(@class,'mantine-Button-label') and normalize-space()='Create Workflow']");
    private final By nameInput = By.xpath("//input[@placeholder='Enter Name' or contains(@placeholder,'Enter Name')]");
    private final By descriptionInput = By.xpath("//textarea[@placeholder='Enter Description' or contains(@placeholder,'Enter Description')]");
    private final By sequentialRadio = By.xpath("//div[@role='radiogroup']//span[normalize-space()='Sequential']");
    private final By saveButton = By.xpath("//span[contains(@class,'mantine-Button-label') and normalize-space()='Save']");

    // Associated processes input
    private final By associatedProcessesInput = By.xpath("//input[contains(@placeholder,'Select Processes') or contains(@class,'mantine-Select-input')]");

    // Edit menu item
    //click on eliipsis button
    private final By threeDotsBtn = By.xpath("//*[@id='mantine-8zpr5cj8c-dropdown']/button[2]/div[2]");
    private final By editConfigurationMenuItem = By.xpath("//div[contains(@class,'mantine-Menu-itemLabel') and normalize-space(text())='Edit Configuration']");

    public WorkflowsPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WaitUtils(driver);
    }

    public void waitForWorkflowTable() {
        wait.waitForVisibility(By.xpath("//table"));
    }

    public boolean verifyWorkflowExists(String workflowName) {
        try {
            WebElement element = driver.findElement(By.xpath("//table//tr//td[contains(text(),'" + workflowName + "']"));

            return element.isDisplayed();
        } catch (NoSuchElementException e) {
            return false; // workflow not found
        }
    }

    public void setEditConfigurationMenuItem(String workflowName) {
        String rowXpath = "//tr[.//td[normalize-space()='" + workflowName + "']]";
        wait.waitForVisibility(By.xpath(rowXpath));

        String svgXpath = rowXpath + "/td[6]/div//*[name()='svg']";

        By ellispsisLocator = By.xpath(svgXpath);
        wait.waitForClickability(ellispsisLocator).click();

        By editConfigLocator = By.xpath("//div[contains(@class, 'mantine-Menu-itemLabel') and normalize-space()='Edit Configuration']");
        wait.clickWhenReady(editConfigLocator);
    }

    // High-level create workflow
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

    public void clickSaveButton() {
        wait.clickWhenReady(saveButton);
    }
// To check if workflow listing is loaded

    public boolean verifyWorkflowsPageLoaded() {
        return wait.waitForVisibility(By.xpath("//span[contains(@class,'mantine-Button-label') and normalize-space()='Create Workflow']")).isDisplayed();
    }

    public void startCreateWorkflow(String workflowName, String description, List<String> associatedProcesses) {
        // Click on "Create Workflow" button
        By createWorkflowBtn = By.xpath("//button[normalize-space()='Create Workflow']");
        wait.clickWhenReady(createWorkflowBtn);

        // Enter workflow name
        By nameField = By.xpath("//input[@name='workflowName']");
        wait.waitForVisibility(nameField).sendKeys(workflowName);

        // Enter description
        By descriptionField = By.xpath("//textarea[@name='workflowDescription']");
        wait.waitForVisibility(descriptionField).sendKeys(description);

        // Select associated processes (if multiple)
        for (String process : associatedProcesses) {
            By processField = By.xpath("//input[@placeholder='Search associated processes']");
            wait.waitForVisibility(processField).sendKeys(process);
            By processOption = By.xpath("//div[contains(@class,'Select-option')]//span[normalize-space()='" + process + "']");
            wait.clickWhenReady(processOption);
        }
        // temporary file needs to remove after debugging
        List<WebElement> rows = driver.findElements(By.xpath("//table//tr"));
        System.out.println("Total rows: " + rows.size());

        WebElement ellipsisBtn = driver.findElement(By.xpath("//tr[.//td[normalize-space()='Loan Application4']]//button[contains(@id,'mantine')]"));
        System.out.println("Ellipsis button text: " + ellipsisBtn.getText());
        ellipsisBtn.click();


        // Instead of save, click Cancel button

        By cancelBtn = By.xpath("//button[normalize-space()='Cancel']");
        wait.clickWhenReady(cancelBtn);
    }

    // To validate error message / Can not create workflow with invalid data
    public void cancelWorkflowCreation() {
        WebElement cancelBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[contains(text(),'Cancel')]")));
        cancelBtn.click();
        // Wait for the create model to disappear
        wait.until(ExpectedConditions.invisibilityOfElementLocated(By.xpath("//div[contains(@class,'workflow-create-modal')]")));

    }

//    // Create workflow and cancel
//    public boolean verifyErrorMessageShown() {
//        return wait.waitForVisibility(By.xpath("//div[contains(@class,'error')]")).isDisplayed();
//    }
    // Check Save button state
    public boolean isSaveButtonEnabled(){
        WebElement saveButton = driver.findElement(By.xpath("//button[normalize-space()='Save']"));
        return saveButton.isEnabled();
    }


    // select processes by typing and clicking the suggestion
    public void selectAssociatedProcesses(List<String> processNames) {
        for (String processName : processNames) {
            try {
                WebElement input = wait.waitForClickability(associatedProcessesInput);
                input.click();
                input.clear();
                input.sendKeys(processName);

                By optionLocator = By.xpath("//div[@role='option']//span[normalize-space(text())=" + quoteXpath(processName) + "]");
                WebElement option = wait.waitForClickability(optionLocator);

                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", option);
                try {
                    option.click();
                } catch (WebDriverException e) {
                    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", option);
                }

                // confirm selection visible (tag/chip)
                By selectedTag = By.xpath("//div[contains(@class,'mantine-MultiSelect-value')]//div[normalize-space(text())=" + quoteXpath(processName) + "]");
                wait.waitForVisibility(selectedTag);

                Thread.sleep(200); // tiny stabilization
            } catch (Exception e) {
                System.err.println("Could not select process: " + processName);
                e.printStackTrace();
            }
        }
    }


    // Helper to safely quote XPath string literals
    private String quoteXpath(String text) {
        if (!text.contains("'")) {
            return "'" + text + "'";
        } else if (!text.contains("\"")) {
            return "\"" + text + "\"";
        } else {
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

}
