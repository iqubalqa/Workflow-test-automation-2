package pages;
import org.openqa.selenium.*;
import pages.DashboardPage;
import pages.LoginPage;
import base.BaseTest;
import tests.EditConfigurationTest;
import utils.WaitUtils;

import java.util.List;
//
//public class WorkflowsPage {
//
//        private final WebDriver driver;
//        private final WaitUtils wait;
//
////        public WorkflowsPage(WebDriver driver) {
////            this.driver = driver;
////            this.wait = new WaitUtils(driver);
////        }
//
//        private By createWorkflowButton = By.xpath("//span[contains(@class, 'mantine-Button-label') and text()='Create Workflow']");
//        private By nameInput = By.xpath("//input[@placeholder='Enter Name' and @data-path='name']");
//        private By descriptionInput = By.xpath("//textarea[@placeholder='Enter Description' and @data-path='description']");
//        private By sequentialRadio = By.xpath("//div[@role='radiogroup']//span[text()='Sequential']");
//        private By AssociatedProcesses = By.xpath("//input[@id='mantine-xhyp3jk5l']");
//    private By saveButton = By.xpath("//span[contains(@class, 'mantine-Button-label') and text()='Save']");
////    private String ellipsisButttonXpath = "//svg[contains(@class, 'tabler-icon-dots-vertical')]";
//    private String EditConfigurationXpath = "//div[contains(@class, 'mantine-Menu-itemLabel') and text()='Edit Configuration']";
//
//    public WorkflowsPage(WebDriver driver) {
//            this.driver = driver;
//            this.wait = new WaitUtils(driver);
//        }
//
//
//    public void setEllipsisButttonXpath(String WorkflowName){
//        By ellipsisBtn  = By.xpath(String.format(ellipsisButttonXpath, WorkflowName));
//        wait.clickWhenReady(ellipsisBtn);
//
//        By EditConfigBtn = By.xpath(EditConfigurationXpath);
//        wait.clickWhenReady(EditConfigBtn);
//    }
////    public void clickEditForWFConfig(String workflowName){
////        // Find the row contaning the workflow name
////        String rowXpath = "//tr[.//td[contains(text(),'" + workflowName + "')]]";
////
////        // Clcik the ellipses assuming its the same row
////        driver.findElement(By.xpath(rowXpath + "//svg[contains(@class, 'tabler-icon-dots-vertical')]")).click();
////        // Click the Edit Configuration option
////        driver.findElement(By.xpath("//div[contains(@class, 'mantine-Menu-itemLabel') and text()='Edit Configuration']")).click();
////
////    }
//
//
//    // You can also add locators for Save or Next buttons here
////     Create workflow-
//        public void clickCreateWorkflowButton() {
//            wait.clickWhenReady(createWorkflowButton);
//        }
//
//        public void enterWorkflowName(String name) {
//            wait.sendKeysWhenReady(nameInput, name);
//        }
//
//        public void enterWorkflowDescription(String description) {
//            wait.sendKeysWhenReady(descriptionInput, description);
//        }
//
//        public void selectWorkflowTypeSequential() {
//            wait.clickWhenReady(sequentialRadio);
//        }
//
//        // A combined method if you prefer
////        public void createWorkflow(String name, String description) {
////            clickCreateWorkflowButton();
//////            waitUtils.pause(2); // Optional visual pause
////            enterWorkflowName(name);
////            enterWorkflowDescription(description);
////            selectWorkflowTypeSequential();
////        }
//
//        public void ClickSaveButton(){
//            wait.clickWhenReady(saveButton);
//        }
//    public void selectAssociatedProcesses(List<String> processNames) {
//        for (String processName : processNames) {
//            try {
//                System.out.println("Typing and selecting process: " + processName);
//
//                // 1. Find and click the search field
//                By inputLocator = By.xpath("//input[@placeholder='Select Processes']");
//                WebElement inputField = wait.waitForClickability(inputLocator);
//                inputField.click();
//                inputField.clear();
//                inputField.sendKeys(processName);
//
//                // 2. Wait for matching dropdown option to appear
//                By dropdownOptionLocator = By.xpath("//div[@role='option']//span[text()='" + processName + "']");
//
//                WebElement dropdownOption = wait.waitForClickability(dropdownOptionLocator);
//
//                // 3. Scroll into view (optional but helps)
//                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", dropdownOption);
//
//                // 4. Try clicking normally first
//                try {
//                    dropdownOption.click();
//                } catch (Exception e) {
//                    System.out.println("Normal click failed, using JS click");
//                    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", dropdownOption);
//                }
//
//                // 5. Wait until the tag appears confirming selection (adjust if tag text appears elsewhere)
//                By tagLocator = By.xpath("//div[contains(@class, 'mantine-MultiSelect-value') and .//div[text()='" + processName + "']]");
//                wait.waitForVisibility(tagLocator);
//
//            } catch (Exception e) {
//                System.out.println("Error selecting process: " + processName);
//                e.printStackTrace();
//            }
//        }
//    }
//
//        public void editWorkflowConfiguration(String workflowName) {
//            String rowXpath = "//tr[.//td[contains(text(),'" + workflowName + "')]]";
//            driver.findElement(By.xpath(rowXpath + "//svg[contains(@class, 'tabler-icon-dots-vertical')]")).click();
//            wait.clickWhenReady(By.xpath("//div[contains(@class, 'mantine-Menu-itemLabel') and text()='Edit Configuration']"));
//        }
//        public void setCreateWorkflowButton(String name, String description){
//            clickCreateWorkflowButton();
//            enterWorkflowName(name);
//            enterWorkflowDescription(description);
//            selectWorkflowTypeSequential();
//            ClickSaveButton();
//
//        }
//    }
//
//
////---------------------------------------------------------------------------------
//
//
//
//
//
//
//
////            public void selectAssociatedProcesses(List<String> processNames) {
////                for (String processName : processNames) {
////                    // Click the dropdown input (you may need to adjust the selector)
////                    WebElement processInput = wait.waitForElementToBeClickable(
////                            By.xpath("//input[@placeholder='Select Processes']")
////                    );
////                    processInput.click();
////                    processInput.clear();
////                    processInput.sendKeys(processName);
////
////                    // Wait for the dropdown suggestion to appear
////                    WebElement dropdownOption = wait.waitForElementToBeClickable(
////                            By.xpath("//p[contains(@class,'mantine-Text-root') and text()='" + processName + "']")
////                    );
////                    dropdownOption.click();
////
////                    // Optional: Pause for stability
//////                    wait.pause(1);
//
//
////public void selectAssociatedProcesses(List<String> processNames) {
////    for (String processName : processNames) {
////        // 1. Wait and click the search input field
////        By processInputLocator = By.xpath("//input[@id='mantine-xhyp3jk5l']");
////        WebElement processInput = wait.waitForElementToBeClickable(processInputLocator);
////        processInput.click();
////        processInput.clear();
////        processInput.sendKeys(processName);
////
////        // 2. Wait for dropdown to show up
////        By dropdownOptionLocator = By.xpath("//p[contains(@class,'mantine-Text-root') and contains(text(), '" + processName + "')]");
////        WebElement dropdownOption = wait.waitForElementToBeClickable(dropdownOptionLocator);
////
////        // 3. Scroll into view (optional)
////        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", dropdownOption);
////
////        // 4. Click on dropdown value
////        dropdownOption.click();
////
////        // 5. Small pause for stability (optional)
////        try {
////            Thread.sleep(500); // Or use FluentWait if needed
////        } catch (InterruptedException e) {
////            e.printStackTrace();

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
    private final By editConfigurationMenuItem = By.xpath("//div[contains(@class,'mantine-Menu-itemLabel') and normalize-space(text())='Edit Configuration']");

    public WorkflowsPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WaitUtils(driver);
    }

    public void waitForWorkflowTable(){
        wait.waitForVisibility(By.xpath("//table"));
    }
    public void setEditConfigurationMenuItem(String workflowName){
        String rowXpath = "//tr[.//td[normalize-space()='" + workflowName + "']]";
        wait.waitForInvisibility(By.xpath(rowXpath));

        By ellispsisLocator = By.xpath(rowXpath + "//svg[contains(@class, 'tabler-icon-dots-vertical')]");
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

    // open edit configuration for a workflow row
    public void editWorkflowConfiguration(String workflowName) {
        // 1. Locate workflow by its name
        By workflowRow = By.xpath("//p[normalize-space()='" + workflowName + "']");
        wait.waitForVisibility(workflowRow);
        // 2. From workflow name, go to its ancestor container and find the ellipsis <svg>
        By ellipsisButton = By.xpath("//p[normalize-space()='" + workflowName + "']/ancestor::div[contains(@class,'mantine-')]//svg[contains(@class,'tabler-icon-dots-vertical')]");
        wait.clickWhenReady(ellipsisButton);

        // 3. Now wait for the dropdown menu and click "Edit Configuration"
        By editConfigurationBtn = By.xpath("//div[@role='menu']//span[normalize-space()='Edit Configuration']");
        wait.waitForVisibility(By.xpath("//div[@role='menu']"));
        wait.clickWhenReady(editConfigurationBtn);

//
////      click the workflows menu first
//        wait.clickWhenReady(By.xpath("//p[normalize-space()='Workflows']"));
//
//        //wait for the table to laod
//        wait.waitForVisibility(By.xpath("//table"));
//        //click the ellipsis for the specific workflow
//        By ellipsisButton = By.xpath("//tr[td[normalize-space()='" + workflowName + "']]//button[contains(@class,'ellipsis')]");
//        //clcik Edit COnfiguration in the dropdown
//        wait.clickWhenReady(By.xpath("//div[contains(@class,'dropdown')]//span[normalize-space()='Edit Configuration']"));
//
//        // locate row using partial or exact match
//        String rowXpath = "//tr[.//td[contains(normalize-space(.)," + quoteXpath(workflowName) + ")]]";
//        By ellipsisLocator = By.xpath(rowXpath + "//*[self::button or self::svg][.//svg[contains(@class,'tabler-icon-dots-vertical')] or contains(@aria-label,'Actions') or contains(@title,'Actions')]");
//
        // Wait for row then click ellipsis
//        wait.waitForVisibility(By.xpath(rowXpath)); // ensure row present
//        WebElement ellipsis = wait.waitForClickability(ellipsisLocator);
//
//
//
//        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", ellipsis);
//        try {
//            ellipsis.click();
//        } catch (WebDriverException e) {
//            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", ellipsis);
//        }
//
//        wait.clickWhenReady(editConfigurationMenuItem);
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