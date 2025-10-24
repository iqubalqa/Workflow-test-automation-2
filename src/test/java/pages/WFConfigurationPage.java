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

import static java.lang.Thread.sleep;

public class WFConfigurationPage {

    private final WebDriver driver;
    private final WaitUtils wait;
    // Locators
//    private By ellipsisBtn = By.xpath("//svg[contains(@class,'tabler-icon-dots-vertical')]");
//    private By plusButton = By.xpath("//*[name()='svg' and contains(@class,'tabler-icon-plus')]");
    private By plusButtons = By.xpath("//*[contains(@class, 'tabler-icon-plus')]");
    private By stepButton = By.xpath("//span[contains(@class, 'mantine-Button-label') and text()='Add Step']");
    private By stepTitle = By.xpath("//input[@placeholder='Enter Title']");
    private By stepDesc = By.xpath("//textarea[@placeholder='Enter Description']");
    private By approvalConditionInput = By.xpath("//input[@placeholder='Select Approval Condition']");
    private By saveButton = By.xpath("//button[.//span[text()='Save']]");
    private By assigneeInput = By.xpath("//input[@placeholder='Select Assignee(s)']");
    private By addStepModal = By.xpath("//div[contains(@class,'mantine-Modal-root')]");
    private WaitUtils explicitWait;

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
        wait.until(ExpectedConditions.visibilityOfElementLocated(plusButtons));
    }

    //    wants to click on tabler icon plus button by indexes

//    public void clickAddStepByIndex(int index) {
//        // XPath index is 1-based, so 1 = first button, 2 = second, etc.
//        By plusButtons = By.xpath("(//*[contains(@class, 'tabler-icon-plus')])[" + index + "]");
//        WebElement plusBtn = wait.waitForClickability(plusButtons);
//        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", plusBtn);
//        plusBtn.click();
//        System.out.println("✅ Clicked on + button #" + index);
//
////        wait.waitForVisibility(addStepModal);
//        WebElement addStepBtn = wait.waitForClickability(stepButton);
//        addStepBtn.click();
//        wait.waitForVisibility(stepTitle);
//        System.out.println("Add step modal opened successfully for step #" + index);
//    }

//public void clickAddStepByIndex(int index) {
//    // Wait for at least one plus button to appear and get the list
//    List<WebElement> plusList = new WebDriverWait(driver, Duration.ofSeconds(10))
//            .until(ExpectedConditions.numberOfElementsToBeMoreThan(plusButtons, 0));
//
//    if (index > plusList.size()) {
//        throw new RuntimeException("❌ No + button found at index " + index + ". Found only " + plusList.size());
//    }
//
//    WebElement plusBtnElement = plusList.get(index - 1);
//    ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", plusBtnElement);
//
//    try {
//        WebElement clickable = new WebDriverWait(driver, Duration.ofSeconds(10))
//                .until(ExpectedConditions.elementToBeClickable(plusBtnElement));
//        clickable.click();
//    } catch (Exception e) {
//        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", plusBtnElement);
//    }
//    System.out.println("✅ Clicked on + button #" + index);
//
//    // --- Wait for Add Step dropdown/modal to open ---
//    try {
//        wait.until(ExpectedConditions.visibilityOfElementLocated(addStepModal));
//    } catch (TimeoutException e) {
//        System.out.println("⚠️ Add Step modal not found yet, retrying...");
//        try {
//            Thread.sleep(1000);
//        } catch (InterruptedException ex) {
//            throw new RuntimeException(ex);
//        }
//    }
//
//    // --- Now wait and click on the "Add Step" button ---
//    By addStepOption = By.xpath("//span[contains(@class, 'mantine-Button-label') and normalize-space()='Add Step']");
//    WebDriverWait webDriverWait = new WebDriverWait(driver, Duration.ofSeconds(10));
//    WebElement addStepBtn = webDriverWait.until(ExpectedConditions.elementToBeClickable(addStepOption));
//
//    ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", addStepBtn);
//    try {
//        addStepBtn.click();
//        System.out.println("✅ Clicked on 'Add Step' option successfully.");
//    } catch (ElementClickInterceptedException ex) {
//        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", addStepBtn);
//        System.out.println("⚙️ Fallback JS click used for 'Add Step'.");
//    }
//
//    // Wait for the Step Title input to ensure modal loaded
//    wait.waitForVisibility(stepTitle);
//    System.out.println("🟢 Add Step modal loaded successfully.");
//}


    /**
     * Clicks the plus button between workflow nodes by index (1-based)
     * Index 1 = first plus button (between Start and first step or Start and End)
     */
    public void clickAddStepByIndex(int index) {
        try {
            // Wait for plus buttons to be present
            WebDriverWait listWait = new WebDriverWait(driver, Duration.ofSeconds(10));
            List<WebElement> buttons = listWait.until(ExpectedConditions.numberOfElementsToBeMoreThan(plusButtons, 0));

            if (index > buttons.size() || index < 1) {
                throw new RuntimeException("❌ Invalid index: " + index + ". Available buttons: " + buttons.size());
            }

            WebElement targetButton = buttons.get(index - 1);

            // Scroll into view using React Flow aware scrolling
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].scrollIntoView({behavior: 'instant', block: 'center', inline: 'center'});",
                    targetButton
            );
            sleep(500);

            // Wait for button to be clickable
            WebDriverWait clickWait = new WebDriverWait(driver, Duration.ofSeconds(10));
            clickWait.until(ExpectedConditions.elementToBeClickable(targetButton));

            // Try normal click first
            try {
                targetButton.click();
                System.out.println("✅ Clicked plus button #" + index);
            } catch (ElementClickInterceptedException e) {
                // Fallback to JS click
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", targetButton);
                System.out.println("✅ Clicked plus button #" + index + " (JS fallback)");
            }

            // Wait for dropdown menu to appear
            sleep(800);

            // Now click on "Add Step" option from dropdown
            clickAddStepOption();

        } catch (Exception e) {
            System.err.println("❌ Failed to click plus button #" + index + ": " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    /**
     * Clicks "Add Step" option from the dropdown menu
     */
    private void clickAddStepOption() {
        try {
            // Wait for "Add Step" button to be visible
            WebDriverWait dropdownWait = new WebDriverWait(driver, Duration.ofSeconds(10));
            WebElement addStepBtn = dropdownWait.until(ExpectedConditions.visibilityOfElementLocated(stepButton));

            sleep(300); // Wait for Mantine animation

            // Scroll and click
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].scrollIntoView({block: 'nearest'});",
                    addStepBtn
            );

            dropdownWait.until(ExpectedConditions.elementToBeClickable(addStepBtn));

            try {
                addStepBtn.click();
                System.out.println("✅ Clicked 'Add Step' option");
            } catch (ElementClickInterceptedException e) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", addStepBtn);
                System.out.println("✅ Clicked 'Add Step' option (JS fallback)");
            }

            // Wait for modal to appear
            WebDriverWait modalWait = new WebDriverWait(driver, Duration.ofSeconds(10));
            modalWait.until(ExpectedConditions.visibilityOfElementLocated(addStepModal));
            modalWait.until(ExpectedConditions.visibilityOfElementLocated(stepTitle));
            System.out.println("✅ Add Step modal opened");

        } catch (Exception e) {
            System.err.println("❌ Failed to click Add Step option: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }








//    public void openAddStep() {
//        By plusButtons = By.xpath("//*[contains(@class, 'tabler-icon-plus')]");
//        WebElement plusBtn = wait.waitForClickability(plusButtons);
//        plusBtn.click();
//        System.out.println(" Clicked on + button #");
//
//        wait.waitForVisibility(addStepModal);
//
//        WebElement addStepBtn = wait.waitForClickability(stepButton);
//        addStepBtn.click();
//
//        wait.waitForVisibility(stepTitle);
//    }

//    public void AddStep() {
//        WebElement plusBtn = wait.waitForClickability(plusButtons);
//        plusBtn.click();
//    }

    public void addStep(String stepName, String description, String approvalCondition, List<String> assignees) throws InterruptedException {
        // --- Enter Title ---
//        By titleLocator = By.xpath("//input[@placeholder='Enter Title']");
        WebElement titleField = wait.waitForVisibility(stepTitle);
        titleField.clear();
        titleField.sendKeys(stepName);

        // --- Enter Description ---
//      By descLocator = By.xpath("//textarea[@placeholder='Enter Description']");
        WebElement desField = wait.waitForVisibility(stepDesc);
        desField.clear();
        desField.sendKeys(description);

        // --- Select Approval Condition ---
//        By approvalDropdown = By.xpath("//input[contains(@class, 'mantine-Select-input') and @placeholder='Select Approval Condition']");
        WebElement approvalInput = wait.waitForClickability(approvalConditionInput);
        approvalInput.click();

        // Select the option dynamically
        By optionLocator = By.xpath("//div[@role='option']//span[normalize-space()='" + approvalCondition + "']");
        WebElement option = wait.waitForClickability(optionLocator);
        option.click();

        // --- Select Assignees ---
//        By assigneeInputLocator = By.xpath("//input[@placeholder='Select Assignee(s)']");
        WebElement assigneeField = wait.waitForClickability(assigneeInput);
//        assigneeField.click();

//        for (String assignee : assignees) {
//            assigneeField.click();
//            assigneeField.clear();
//            assigneeField.sendKeys(assignee);
//
//            By assigneeOption = By.xpath("//div[@role='option']//span[normalize-space()='" + assignee + "']");
//            WebElement assigneeOptionElement = wait.waitForClickability(assigneeOption);
//            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", assigneeOptionElement);
//            assigneeOptionElement.click();
//
//            System.out.println("Selected Assignee: " + assignee);
//        }
//        wait.waitForInvisibility(addStepModal);
//        System.out.println("Step model added:" + stepName);
        for (String assignee : assignees) {
            WebElement assigneeFields = wait.waitForVisibility(assigneeInput);
            assigneeFields.clear();
            assigneeFields.sendKeys(assignee);

            // Wait for dropdown to appear with the matching name
            By dropdownOption = By.xpath("//div[contains(@class, 'option') and contains(., '" + assignee + "')]");

            try {
                // Wait for the dropdown to appear
                // Wait for the dropdown to appear
                WebElement options = new WebDriverWait(driver, Duration.ofSeconds(5))
                        .until(ExpectedConditions.visibilityOfElementLocated(dropdownOption));
                sleep(500); // short delay to stabilize dynamic rendering
                options.click();
            } catch (Exception e) {
                System.out.println("⚠️ Dropdown option not found for: " + assignee + ". Trying fallback click.");

                // Fallback: use keyboard (press down + enter)
                assigneeField.sendKeys(Keys.ARROW_DOWN);
                assigneeField.sendKeys(Keys.ENTER);
            }

            sleep(1000); // wait briefly before adding next assignee
        }
        clickSaveButton();

    }


    /**
     * Safe method to click the Save button, handling overlay and scroll issues.
     */
    private void clickSaveButton() {
        By saveBtnLocator = By.xpath("//button[.//span[normalize-space()='Save']]");

        WebDriverWait waitDriver = new WebDriverWait(driver, Duration.ofSeconds(15));
        WebElement saveBtn = waitDriver.until(ExpectedConditions.visibilityOfElementLocated(saveBtnLocator));

        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", saveBtn);

        try {
            waitDriver.until(ExpectedConditions.elementToBeClickable(saveBtn));
            saveBtn.click();
            System.out.println("✅ Clicked on Save button normally.");
        } catch (ElementClickInterceptedException | TimeoutException e) {
            System.out.println("⚠️ Normal click failed. Trying JavaScript click for Save button.");
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", saveBtn);
        }

        // Optional: wait for modal to close or confirmation toast
        try {
            waitDriver.until(ExpectedConditions.invisibilityOfElementLocated(saveBtnLocator));
            System.out.println("✅ Save button action completed, modal closed.");
        } catch (Exception ignored) {
            System.out.println("ℹ️ Modal might persist briefly after Save.");
        }
    }
}



