package pages;
import org.openqa.selenium.JavascriptExecutor;
import pages.DashboardPage;
import pages.LoginPage;
import base.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import tests.EditConfigurationTest;
import utils.WaitUtils;

import java.util.List;

public class WorkflowsPage {

        private WebDriver driver;
        private WaitUtils wait;

//        public WorkflowsPage(WebDriver driver) {
//            this.driver = driver;
//            this.wait = new WaitUtils(driver);
//        }

        private By createWorkflowButton = By.xpath("//span[contains(@class, 'mantine-Button-label') and text()='Create Workflow']");
        private By nameInput = By.xpath("//input[@placeholder='Enter Name' and @data-path='name']");
        private By descriptionInput = By.xpath("//textarea[@placeholder='Enter Description' and @data-path='description']");
        private By sequentialRadio = By.xpath("//div[@role='radiogroup']//span[text()='Sequential']");
        private By AssociatedProcesses = By.xpath("//input[@id='mantine-xhyp3jk5l']");
    private By saveButton = By.xpath("//span[contains(@class, 'mantine-Button-label') and text()='Save']");
    private String ellipsisButttonXpath = "//svg[contains(@class, 'tabler-icon-dots-vertical')]";
    private String EditConfigurationXpath = "//div[contains(@class, 'mantine-Menu-itemLabel') and text()='Edit Configuration']";

    public WorkflowsPage(WebDriver driver) {
            this.driver = driver;
            this.wait = new WaitUtils(driver);
        }


    public void setEllipsisButttonXpath(String WorkflowName){
        By ellipsisBtn  = By.xpath(String.format(ellipsisButttonXpath, WorkflowName));
        wait.clickWhenReady(ellipsisBtn);

        By EditConfigBtn = By.xpath(EditConfigurationXpath);
        wait.clickWhenReady(EditConfigBtn);
    }
//    public void clickEditForWFConfig(String workflowName){
//        // Find the row contaning the workflow name
//        String rowXpath = "//tr[.//td[contains(text(),'" + workflowName + "')]]";
//
//        // Clcik the ellipses assuming its the same row
//        driver.findElement(By.xpath(rowXpath + "//svg[contains(@class, 'tabler-icon-dots-vertical')]")).click();
//        // Click the Edit Configuration option
//        driver.findElement(By.xpath("//div[contains(@class, 'mantine-Menu-itemLabel') and text()='Edit Configuration']")).click();
//
//    }


    // You can also add locators for Save or Next buttons here

        public void clickCreateWorkflowButton() {
            wait.clickWhenReady(createWorkflowButton);
        }

        public void enterWorkflowName(String name) {
            wait.sendKeysWhenReady(nameInput, name);
        }

        public void enterWorkflowDescription(String description) {
            wait.sendKeysWhenReady(descriptionInput, description);
        }

        public void selectWorkflowTypeSequential() {
            wait.clickWhenReady(sequentialRadio);
        }

        // A combined method if you prefer
//        public void createWorkflow(String name, String description) {
//            clickCreateWorkflowButton();
////            waitUtils.pause(2); // Optional visual pause
//            enterWorkflowName(name);
//            enterWorkflowDescription(description);
//            selectWorkflowTypeSequential();
//        }

        public void ClickSaveButton(){
            wait.clickWhenReady(saveButton);
        }
    public void selectAssociatedProcesses(List<String> processNames) {
        for (String processName : processNames) {
            try {
                System.out.println("Typing and selecting process: " + processName);

                // 1. Find and click the search field
                By inputLocator = By.xpath("//input[@placeholder='Select Processes']");
                WebElement inputField = wait.waitForClickability(inputLocator);
                inputField.click();
                inputField.clear();
                inputField.sendKeys(processName);

                // 2. Wait for matching dropdown option to appear
                By dropdownOptionLocator = By.xpath("//div[@role='option']//span[text()='" + processName + "']");

                WebElement dropdownOption = wait.waitForClickability(dropdownOptionLocator);

                // 3. Scroll into view (optional but helps)
                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", dropdownOption);

                // 4. Try clicking normally first
                try {
                    dropdownOption.click();
                } catch (Exception e) {
                    System.out.println("Normal click failed, using JS click");
                    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", dropdownOption);
                }

                // 5. Wait until the tag appears confirming selection (adjust if tag text appears elsewhere)
                By tagLocator = By.xpath("//div[contains(@class, 'mantine-MultiSelect-value') and .//div[text()='" + processName + "']]");
                wait.waitForVisibility(tagLocator);

            } catch (Exception e) {
                System.out.println("Error selecting process: " + processName);
                e.printStackTrace();
            }
        }
    }

        public void editWorkflowConfiguration(String workflowName) {
            String rowXpath = "//tr[.//td[contains(text(),'" + workflowName + "')]]";
            driver.findElement(By.xpath(rowXpath + "//svg[contains(@class, 'tabler-icon-dots-vertical')]")).click();
            wait.clickWhenReady(By.xpath("//div[contains(@class, 'mantine-Menu-itemLabel') and text()='Edit Configuration']"));
        }
    }


//---------------------------------------------------------------------------------







//            public void selectAssociatedProcesses(List<String> processNames) {
//                for (String processName : processNames) {
//                    // Click the dropdown input (you may need to adjust the selector)
//                    WebElement processInput = wait.waitForElementToBeClickable(
//                            By.xpath("//input[@placeholder='Select Processes']")
//                    );
//                    processInput.click();
//                    processInput.clear();
//                    processInput.sendKeys(processName);
//
//                    // Wait for the dropdown suggestion to appear
//                    WebElement dropdownOption = wait.waitForElementToBeClickable(
//                            By.xpath("//p[contains(@class,'mantine-Text-root') and text()='" + processName + "']")
//                    );
//                    dropdownOption.click();
//
//                    // Optional: Pause for stability
////                    wait.pause(1);


//public void selectAssociatedProcesses(List<String> processNames) {
//    for (String processName : processNames) {
//        // 1. Wait and click the search input field
//        By processInputLocator = By.xpath("//input[@id='mantine-xhyp3jk5l']");
//        WebElement processInput = wait.waitForElementToBeClickable(processInputLocator);
//        processInput.click();
//        processInput.clear();
//        processInput.sendKeys(processName);
//
//        // 2. Wait for dropdown to show up
//        By dropdownOptionLocator = By.xpath("//p[contains(@class,'mantine-Text-root') and contains(text(), '" + processName + "')]");
//        WebElement dropdownOption = wait.waitForElementToBeClickable(dropdownOptionLocator);
//
//        // 3. Scroll into view (optional)
//        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", dropdownOption);
//
//        // 4. Click on dropdown value
//        dropdownOption.click();
//
//        // 5. Small pause for stability (optional)
//        try {
//            Thread.sleep(500); // Or use FluentWait if needed
//        } catch (InterruptedException e) {
//            e.printStackTrace();





