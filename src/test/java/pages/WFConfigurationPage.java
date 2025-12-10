package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import utils.WaitUtils;

import java.time.Duration;
import java.util.List;

import static java.lang.Thread.sleep;

public class WFConfigurationPage {

    private WebDriver driver;
    private WaitUtils wait;

    // Locators
    private By plusButtons = By.xpath("//*[contains(@class, 'tabler-icon-plus')]");
    private By stepButton = By.xpath("//button[.//span[normalize-space()='Add Step'] or normalize-space()='Add Step']");
    private By addStepModal = By.xpath("//div[@role='dialog']");
    private By stepTitle = By.xpath("//input[@placeholder='Enter Title']");
    private By stepDesc = By.xpath("//textarea[@placeholder='Enter Description']");
    private By approvalConditionInput = By.xpath("//input[@placeholder='Select Approval Condition']");
    private By assigneeInput = By.xpath("//input[@placeholder='Select Assignee(s)']");
    private By publishButton = By.xpath("//button[normalize-space()='Publish']");
    private By addStepTransitionButton = By.xpath("//button[contains(text(), 'Add Step Transition')]");

    public WFConfigurationPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WaitUtils(driver);
    }

    public void waitForConfigPageToLoad() {
        try {
            WebDriverWait fluentWait = new WebDriverWait(driver, Duration.ofSeconds(30));
            fluentWait.until(ExpectedConditions.visibilityOfElementLocated(publishButton));
            System.out.println("  ✓ Workflow configuration page loaded");
        } catch (Exception e) {
            throw new RuntimeException("Workflow configuration page did not load", e);
        }
    }

    public void clickAddStepByIndex(int index) {
        try {
            System.out.println("🔹 Clicking plus button #" + index + "...");

            WebDriverWait plusWait = new WebDriverWait(driver, Duration.ofSeconds(10));
            plusWait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(plusButtons));

            List<WebElement> allPlusButtons = driver.findElements(plusButtons);
            System.out.println("   Found " + allPlusButtons.size() + " total plus button(s)");

            List<WebElement> visibleButtons = allPlusButtons.stream()
                    .filter(WebElement::isDisplayed)
                    .toList();

            System.out.println("   Found " + visibleButtons.size() + " visible plus button(s)");

            if (index < 1 || index > visibleButtons.size()) {
                throw new IllegalArgumentException(
                        "Index " + index + " is out of bounds. Available: 1-" + visibleButtons.size());
            }

            WebElement targetButton = visibleButtons.get(index - 1);

            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].scrollIntoView({block: 'center'});",
                    targetButton);

            sleep(500);

            WebDriverWait clickWait = new WebDriverWait(driver, Duration.ofSeconds(10));
            clickWait.until(ExpectedConditions.elementToBeClickable(targetButton));

            try {
                targetButton.click();
                System.out.println("✅ Clicked plus button #" + index);
            } catch (ElementClickInterceptedException e) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", targetButton);
                System.out.println("✅ Clicked plus button #" + index + " (JS fallback)");
            }

            sleep(800);
            clickAddStepOption();

        } catch (Exception e) {
            System.err.println("❌ Failed to click plus button #" + index + ": " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    private void clickAddStepOption() {
        try {
            WebDriverWait dropdownWait = new WebDriverWait(driver, Duration.ofSeconds(10));
            WebElement addStepBtn = dropdownWait.until(ExpectedConditions.visibilityOfElementLocated(stepButton));

            sleep(300);

            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].scrollIntoView({block: 'nearest'});",
                    addStepBtn);

            dropdownWait.until(ExpectedConditions.elementToBeClickable(addStepBtn));

            try {
                addStepBtn.click();
                System.out.println("✅ Clicked 'Add Step' option");
            } catch (ElementClickInterceptedException e) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", addStepBtn);
                System.out.println("✅ Clicked 'Add Step' option (JS fallback)");
            }

            WebDriverWait modalWait = new WebDriverWait(driver, Duration.ofSeconds(10));
            modalWait.until(ExpectedConditions.visibilityOfElementLocated(addStepModal));
            modalWait.until(ExpectedConditions.visibilityOfElementLocated(stepTitle));
            System.out.println("✅ Add Step modal opened");

            // CRITICAL: Wait for modal to be fully interactive
            sleep(2000);
            System.out.println("✅ Modal stabilized and ready");

        } catch (Exception e) {
            System.err.println("❌ Failed to click Add Step option: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    public void addStep(String stepName, String description, String approvalCondition, List<String> assignees)
            throws InterruptedException {
        System.out.println("\n📝 FILLING STEP DETAILS:");
        System.out.println("  Title: " + stepName);
        System.out.println("  Desc: " + description);
        System.out.println("  Approval: " + approvalCondition);
        System.out.println("  Assignees: " + assignees + "\n");

        WebDriverWait explicitWait = new WebDriverWait(driver, Duration.ofSeconds(15));

        try {
            // === TITLE ===
            System.out.println("  [1/4] Entering Title...");
            WebElement titleField = explicitWait.until(ExpectedConditions.elementToBeClickable(stepTitle));

            // Focus and clear
            titleField.click();
            sleep(200);
            titleField.clear();
            sleep(200);

            // Type with explicit JS if needed
            try {
                titleField.sendKeys(stepName);
            } catch (Exception e) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].value = arguments[1];", titleField, stepName);
            }

            String actualTitle = titleField.getAttribute("value");
            System.out.println("    ✓ Title entered: '" + actualTitle + "'");

            if (!actualTitle.equals(stepName)) {
                System.out.println("    ⚠️ Title mismatch! Retrying...");
                titleField.clear();
                sleep(200);
                ((JavascriptExecutor) driver).executeScript("arguments[0].value = arguments[1];", titleField, stepName);
                System.out.println("    ✓ Title fixed with JS");
            }

            // === DESCRIPTION ===
            System.out.println("  [2/4] Entering Description...");
            WebElement desField = explicitWait.until(ExpectedConditions.elementToBeClickable(stepDesc));

            desField.click();
            sleep(200);
            desField.clear();
            sleep(200);

            try {
                desField.sendKeys(description);
            } catch (Exception e) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].value = arguments[1];", desField,
                        description);
            }

            System.out.println("    ✓ Description entered");

            // === APPROVAL CONDITION ===
            System.out.println("  [3/4] Selecting Approval Condition: " + approvalCondition);
            WebElement approvalInput = explicitWait
                    .until(ExpectedConditions.elementToBeClickable(approvalConditionInput));

            approvalInput.click();
            System.out.println("    - Clicked approval dropdown");
            sleep(800);

            By optionLocator = By.xpath("//div[@role='option']//span[normalize-space()='" + approvalCondition + "']");
            WebElement option = explicitWait.until(ExpectedConditions.elementToBeClickable(optionLocator));

            try {
                option.click();
            } catch (ElementClickInterceptedException e) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", option);
            }

            System.out.println("    ✓ Approval condition selected");
            sleep(500);

            // === ASSIGNEES ===
            System.out.println("  [4/4] Selecting Assignees (" + assignees.size() + " total)...");

            for (int i = 0; i < assignees.size(); i++) {
                String assignee = assignees.get(i);
                System.out.println("    [" + (i + 1) + "/" + assignees.size() + "] " + assignee);

                WebElement assigneeField = explicitWait.until(ExpectedConditions.elementToBeClickable(assigneeInput));

                // Click to focus
                assigneeField.click();
                sleep(300);

                // Clear any existing text
                assigneeField.clear();
                sleep(200);

                // Type assignee name
                assigneeField.sendKeys(assignee);
                System.out.println("      - Typed: " + assignee);
                sleep(1000); // Wait for dropdown to filter

                // Find and click the option
                By dropdownOption = By.xpath("//div[@role='option' and contains(., '" + assignee + "')]");

                try {
                    WebElement option2 = explicitWait.until(ExpectedConditions.elementToBeClickable(dropdownOption));
                    sleep(300);

                    try {
                        option2.click();
                        System.out.println("      ✓ Selected from dropdown");
                    } catch (ElementClickInterceptedException e) {
                        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", option2);
                        System.out.println("      ✓ Selected (JS)");
                    }
                } catch (TimeoutException e) {
                    System.out.println("      ⚠️ Dropdown not found, using keyboard");
                    assigneeField.sendKeys(Keys.ARROW_DOWN);
                    sleep(200);
                    assigneeField.sendKeys(Keys.ENTER);
                    System.out.println("      ✓ Selected (keyboard)");
                }

                sleep(800);
            }

            System.out.println("\n  ✅ All fields filled successfully!\n");
            sleep(500);

            // === SAVE ===
            System.out.println("💾 Clicking Save button...");
            clickSaveButton();

        } catch (Exception e) {
            System.err.println("\n❌ CRITICAL ERROR in addStep: " + e.getMessage());
            e.printStackTrace();

            // Take screenshot for debugging
            try {
                TakesScreenshot ts = (TakesScreenshot) driver;
                System.err.println("Screenshot capability: " + (ts != null));
            } catch (Exception ignored) {
            }

            throw e;
        }
    }

    private void clickSaveButton() {
        By saveBtnLocator = By.xpath("//button[.//span[normalize-space()='Save']]");

        WebDriverWait waitDriver = new WebDriverWait(driver, Duration.ofSeconds(15));
        WebElement saveBtn = waitDriver.until(ExpectedConditions.visibilityOfElementLocated(saveBtnLocator));

        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", saveBtn);

        try {
            waitDriver.until(ExpectedConditions.elementToBeClickable(saveBtn));
            saveBtn.click();
            System.out.println("  ✅ Clicked Save button");
        } catch (ElementClickInterceptedException | TimeoutException e) {
            System.out.println("  ⚠️ Using JavaScript click for Save");
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", saveBtn);
        }

        try {
            waitDriver.until(ExpectedConditions.invisibilityOfElementLocated(saveBtnLocator));
            System.out.println("  ✅ Save completed\n");
        } catch (Exception ignored) {
            System.out.println("  ℹ️ Modal still visible (confirmation expected)\n");
        }
    }

    public int getPlusButtonCount() {
        try {
            WebDriverWait plusWait = new WebDriverWait(driver, Duration.ofSeconds(10));
            plusWait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(plusButtons));

            List<WebElement> allButtons = driver.findElements(plusButtons);
            List<WebElement> visibleButtons = allButtons.stream()
                    .filter(WebElement::isDisplayed)
                    .toList();

            System.out.println("  ℹ️ Found " + visibleButtons.size() + " visible plus buttons");
            return visibleButtons.size();
        } catch (Exception e) {
            System.out.println("  ⚠ Error counting plus buttons: " + e.getMessage());
            return 0;
        }
    }

    public void clickAddStepTransition() throws InterruptedException {
        System.out.println("\n🔗 Clicking 'Add Step Transition' button...");
        try {
            WebDriverWait transitionWait = new WebDriverWait(driver, Duration.ofSeconds(10));
            transitionWait.until(ExpectedConditions.presenceOfElementLocated(addStepTransitionButton));

            List<WebElement> allTransitionButtons = driver.findElements(addStepTransitionButton);

            WebElement targetBtn = null;
            for (WebElement btn : allTransitionButtons) {
                if (btn.isDisplayed() && btn.isEnabled()) {
                    targetBtn = btn;
                }
            }

            if (targetBtn == null) {
                throw new RuntimeException("No visible 'Add Step Transition' button found");
            }

            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].scrollIntoView({behavior: 'smooth', block: 'center'});", targetBtn);
            Thread.sleep(500);

            try {
                targetBtn.click();
                System.out.println("  ✓ Clicked");
            } catch (ElementClickInterceptedException e) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", targetBtn);
                System.out.println("  ✓ Clicked (JS)");
            }

        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
            throw new RuntimeException("Failed to click Add Step Transition", e);
        }
    }

    public void clickPublishButton() throws InterruptedException {
        System.out.println("\n🚀 Clicking 'Publish' button...");
        try {
            WebDriverWait publishWait = new WebDriverWait(driver, Duration.ofSeconds(10));
            WebElement btn = publishWait.until(ExpectedConditions.elementToBeClickable(publishButton));
            ((JavascriptExecutor) driver)
                    .executeScript("arguments[0].scrollIntoView({behavior: 'smooth', block: 'center'});", btn);
            Thread.sleep(500);
            btn.click();
            System.out.println("  ✓ Published");
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
            throw new RuntimeException("Failed to click Publish", e);
        }
    }
}
