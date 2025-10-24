package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.WaitUtils;
import java.time.Duration;
import java.util.List;
import java.util.Map;

public class StepConfigurationPage {
    private WebDriver driver;
    private WaitUtils wait;

    // Locators --------

    private By confirmationMsg = By.xpath("//*[contains(text(),'Step details have been saved successfully. Would you like to continue with its configuration?')]");
    private By yesBtn = By.xpath("//button[.//span[contains(normalize-space(),'Yes')]]");
    private By noBtn = By.xpath("//span[contains(@class,'mantine-Button-label') and normalize-space(.)='No']");
    private By saveBtn = By.xpath("//button[normalize-space()='Save']");
    private By tatusesDropdown = By.xpath("//*[@placeholder='Select Status(es)']");
    private By saveConfigBtn = By.xpath("//button[normalize-space()='Save' and not(ancestor::div[contains(@style,'display: none')])]");
    private By saveButton = By.xpath("//button[normalize-space()='Save']");
    private By statusOptions = By.xpath("//div[contains(@class,'mantine-Card-root')]//p");
    private By transitionSection = By.xpath("//p[text()='Transition']/ancestor::div[contains(@class,'Group-root')]");// Each status like "In Progress", "Completed"
    private By transitionCheckboxes = By.xpath("//label[contains(@class,'Checkbox-label')]"); // e.g., COMPLETED

    public StepConfigurationPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WaitUtils(driver);
    }

    public void confirmStepConfiguration(boolean continueConfig) {
        try {
            // Wait until confirmation message is visible
            WebElement confirmation = new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(ExpectedConditions.visibilityOfElementLocated(confirmationMsg));

            if (continueConfig) {
                // Wait until Yes button is clickable and click
                WebElement yesButton = new WebDriverWait(driver, Duration.ofSeconds(10))
                        .until(ExpectedConditions.elementToBeClickable(yesBtn));
                yesButton.click();
                System.out.println("Clicked on 'Yes' button to continue configuration.");
            } else {
                // Wait until No button is clickable and click
                WebElement noButton = new WebDriverWait(driver, Duration.ofSeconds(10))
                        .until(ExpectedConditions.elementToBeClickable(noBtn));
                noButton.click();
                System.out.println("Clicked on 'No' button to cancel configuration.");
            }

        } catch (TimeoutException e) {
            System.out.println("Timeout waiting for confirmation dialog or buttons: " + e.getMessage());
        } catch (Exception e) {
            System.out.println("Unexpected error while confirming step configuration: " + e.getMessage());
        }
    }

//    -------------- helper method --------

//    /**
//     * Clicks the "Edit Transitions" button between two configured steps.
//     * For example, between Step 1 and Step 2.
//     */
//    public void clickEditTransitionBetweenSteps(String fromStepName, String toStepName) {
//        try {
//            String xpath = String.format(
//                    "//div[contains(@class,'step-row')][.//p[normalize-space()='%s']]//following::div[contains(@class,'step-row')][.//p[normalize-space()='%s']]//button[contains(.,'Edit Transition')]",
//                    fromStepName, toStepName
//            );
//            WebElement editBtn = wait.waitForClickability(By.xpath(xpath));
//            editBtn.click();
//            System.out.println("✅ Clicked 'Edit Transition' between steps: " + fromStepName + " → " + toStepName);
//        } catch (Exception e) {
//            System.out.println("❌ Could not click Edit Transition button: " + e.getMessage());
//        }
//    }


    // ----------Select multiple statuses -----------

    public void selectStatuses(List<String> statuses) {
        if (statuses == null || statuses.isEmpty()) return;

        for (String status : statuses) {
            // Open/re-open dropdown
            WebElement dropdown = wait.waitForClickability(tatusesDropdown);
            dropdown.click();

            // Select the option (supports both <div role="option"> and <p> elements)
            By optionLocator = By.xpath(
                    "//div[@role='option' and normalize-space()='" + status + "']");
            wait.waitForClickability(optionLocator).click();
        }
        // close dropdown by pressing ESC
        driver.switchTo().activeElement().sendKeys(Keys.ESCAPE);
    }


//    public void expandAndConfigureStatus(String status, List<String> optionsToCheck) {
//        // Expand the status row (click caret/plus button near status)
//        By expandIcon = By.xpath("//div[contains(@class,'status-item')]//span[normalize-space()='" + status + "']/ancestor::div[contains(@class,'status-item')]//*[name()='svg' and contains(@class,'tabler-icon-plus')]");
//        wait.waitForClickability(expandIcon).click();
//
//        // Now tick checkboxes for this status
//        for (String option : optionsToCheck) {
//            By checkbox = By.xpath("//label[normalize-space()='" + option + "']/preceding-sibling::input[@type='checkbox']");
//            WebElement cb = wait.waitForClickability(checkbox);
//            if (!cb.isSelected()) {
//                cb.click();
//            }
//        }
//    }
//
//    public WebElement getStatusIcon(String status) {
//        String dynamicXpath = "//p[normalize-space()='" + status + "']/preceding::span[contains(@class,'ActionIcon-icon')][1]";
//        return driver.findElement(By.xpath(dynamicXpath));
//    }

    // Expand a status by clicking its icon
    private void expandStatus(String status) {
        String iconXpath = "//p[normalize-space()='" + status + "']/ancestor::div[contains(@class,'mantine-Card-root')]//button[contains(@class,'ActionIcon-root')]";
        WebElement icon = wait.waitForClickability(By.xpath(iconXpath));
        icon.click();
        System.out.println("Expanded status: " + status);
    }

//    private void selectCheckBOxesForStatus(String status, String checkboxLabel) {
//        String checkboxXpath = "//div[contains(@class,'status-item')][.//p[normalize-space()='" + status + "']]//label[normalize-space()='" + checkboxLabel + "']/preceding-sibling::input[@type='checkbox']";
//        WebElement checkbox = wait.waitForClickability(By.xpath(checkboxXpath));
//        if (!checkbox.isSelected()) {
//            checkbox.click();
//        }
//    }

//    public void addTransition(String transitionName) {
//        By transitionCheckbox = By.xpath("//label[contains(text(),'" + transitionName + "')]/preceding-sibling::input");
//        WebElement checkbox = wait.waitForClickability(transitionCheckbox);
//
//        if (!checkbox.isSelected()) {
//            checkbox.click();
//        }
//    }
//    public void expandStatusCardByName(String statusName) {
//        try {
//            String xpath = String.format(
//                    "//label[normalize-space(text())='%s']/ancestor::div[contains(@class,'status-card')]//*[name()='svg' and contains(@class,'tabler-icon-chevron-right')]",
//                    statusName
//            );
//            WebElement chevron = driver.findElement(By.xpath(xpath));
//            chevron.click();
//            System.out.println("Expanded status card for: " + statusName);
//        } catch (Exception e) {
//            System.out.println("Could not expand card for status: " + statusName);
//        }
//    }

//    public void expandStatusCardByIndex(int index) {
//        try {
//            String xpath = String.format(
//                    "(//*[name()='svg'][contains(@class,'tabler-icon-chevron-right')])[%d]",
//                    index
//            );
//            WebElement chevron = driver.findElement(By.xpath(xpath));
//            chevron.click();
//            System.out.println("✅ Expanded status card at index: " + index);
//        } catch (Exception e) {
//            System.out.println("❌ Could not expand card at index: " + index);
//        }
//    }

    // --------------------method to mark multiple chek boxes by id --------

//    /**
//     * Mark one or more transition checkboxes by their unique IDs.
//     * Example IDs: mantine-vjl2x0p8n, mantine-abc123
//     */
//    public void markTransitionCheckboxesByIds(List<String> checkboxIds) {
//        for (String id : checkboxIds) {
//            try {
//                By checkboxLocator = By.id(id);
//                WebElement checkbox = wait.until(ExpectedConditions.elementToBeClickable(checkboxLocator));
//
//                if (!checkbox.isSelected()) {
//                    checkbox.click();
//                    System.out.println("✅ Checkbox with ID '" + id + "' marked.");
//                } else {
//                    System.out.println("ℹ️ Checkbox with ID '" + id + "' is already selected.");
//                }
//
//            } catch (Exception e) {
//                System.out.println("❌ Could not click checkbox with ID: " + id + " → " + e.getMessage());
//            }
//        }
//    }

    /**
     * Expand a status card by name (like "In Progress", "Completed")
     */
//    private void expandStatusByName(String statusName) {
//        String expandXpath = "//p[normalize-space()='" + statusName + "']/ancestor::div[contains(@class,'mantine-Card-root')]//button[contains(@class,'ActionIcon-root')]";
//        WebElement expandBtn = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(expandXpath)));
//        expandBtn.click();
//        System.out.println("✅ Expanded status: " + statusName);
//    }

    /**
     * Marks all checkboxes inside a status card (based on their unique mantine-* IDs).
     */
    public void markAllCheckboxesForStatus(String statusName) {
        // Ensure the status card is expanded
        expandStatus(statusName);

        // Collect all checkboxes inside this status card
        String checkboxXpath = "//div[contains(@class,'mantine-Card-root') and .//p[normalize-space()='" + statusName + "']]//input[@type='checkbox']";
        List<WebElement> checkboxes = driver.findElements(By.xpath(checkboxXpath));

        System.out.println("Found " + checkboxes.size() + " checkboxes in status: " + statusName);

        for (WebElement checkbox : checkboxes) {
            if (!checkbox.isSelected()) {
                try {
                    checkbox.click(); // Try normal click
                } catch (Exception e) {
                    // Fallback: JS click in case Selenium can't click hidden styled inputs
                    ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", checkbox);
                }
                System.out.println("✔ Checked: " + checkbox.getAttribute("id"));
            } else {
                System.out.println("ℹ Already selected: " + checkbox.getAttribute("id"));
            }
        }
    }

    // ---------------- Mark Initial State ----------------
    /**
     * Marks one status as Initial State.
     */
//    public void markInitialState(String status) {
//        expandStatus(status);
//        By checkboxLocator = By.xpath(
//                "//div[contains(@class,'mantine-Card-root') and .//p[normalize-space()='" + status + "']]//label[normalize-space()='Initial State']/preceding-sibling::input"
//        );
//        WebElement checkbox = wait.waitForClickability(checkboxLocator);
//        if (!checkbox.isSelected()) {
//            checkbox.click();
//            System.out.println("⭐ Marked '" + status + "' as Initial State");
//        }
//    }
    // ---------------- Mark Transition(s) ----------------

    /**
     * Marks transition checkboxes inside a given status.
     * Example: options = ["Transition State", "Completed", "In Progress"]
     */
//    public void markTransitions(String status, List<String> options) {
//        // Make sure status is expanded
//        expandStatus(status);
//
//        for (String option : options) {
//            String xpath = "//div[contains(@class,'status-item')][.//p[normalize-space()='"
//                    + status + "']]//label[normalize-space()='"
//                    + option + "']/preceding-sibling::input[@type='checkbox']";
//
//            WebElement checkbox = wait.waitForClickability(By.xpath(xpath));
//            if (!checkbox.isSelected()) {
//                checkbox.click();
//            }
//        }
//    }
//    public void markTransitionState(String stateName) {
//        String xpath = String.format(
//                "//label[normalize-space(text())='%s']/preceding-sibling::div/input[@type='checkbox']",
//                stateName);
//        WebElement checkbox = driver.findElement(By.xpath(xpath));
//        if (!checkbox.isSelected()) {
//            checkbox.click();
//        }
//    }

// -----------------------------------------newly added methods 19-09 --------------------

    /**
     * Ensure the card for the given status is expanded so its checkboxes are visible.
     */
//    private void ensureStatusExpanded(String status) {
//        String cardXpath = "//div[contains(@class,'mantine-Card-root') and .//p[normalize-space()='" + status + "']]";
//        By expandedMarker = By.xpath(cardXpath + "//*[contains(@class,'mantine-Checkbox-root')]");
//
//        if (driver.findElements(expandedMarker).isEmpty()) {
//            By expandBtn = By.xpath(cardXpath + "//button[contains(@class,'ActionIcon-root')]");
//            WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(expandBtn));
//            btn.click();
//            wait.until(ExpectedConditions.visibilityOfElementLocated(expandedMarker));
//        }
//    }


    /**
     * Clicks a checkbox inside the given status card by its visible label text.
     */
//    private void clickCheckbox(String status, String checkboxLabel) {
//        ensureStatusExpanded(status);
//
//        String checkboxXpath =
//                "//div[contains(@class,'mantine-Card-root') and .//p[normalize-space()='" + status + "']]" +
//                        "//div[contains(@class,'mantine-Checkbox-root') and .//p[normalize-space()='" + checkboxLabel + "']]" +
//                        "//input[@type='checkbox']";
//
//        WebElement checkbox = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(checkboxXpath)));
//
//        if (!checkbox.isSelected()) {
//            try {
//                checkbox.click();
//            } catch (Exception e) {
//                ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", checkbox);
//            }
//        }
//    }

    /**
     * Public API for Initial State
     */
    public void markInitialState(String status) {
        String xpath = "//div[contains(@class,'mantine-Card-root') and .//p[normalize-space()='" + status + "']]//label[contains(normalize-space(),'Initial State')]//preceding::input[@type='checkbox'][1]";
        By initialStateCheckbox = By.xpath(xpath);

        WebElement checkbox = wait.waitForClickability(initialStateCheckbox);
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", checkbox);

        if (!checkbox.isSelected()) {
            checkbox.click();
            System.out.println("✅ Marked '" + status + "' as Initial State");
        } else {
            System.out.println("ℹ️ '" + status + "' was already marked as Initial State");
        }
    }


//    /** Public API for marking one or more transition checkboxes */
//    public void markTransitionsForStatus(String status, List<String> transitionLabels) {
//        for (String label : transitionLabels) {
//            clickCheckbox(status, label);
//        }
//    }

    // Expand status and tick transition checkboxes by value
//    public void markTransitionsForStatus(String status, List<String> transitionValues) {
//        // Always expand the status first
//        expandStatus(status);
//
//        for (String value : transitionValues) {
//            String checkboxXpath = "//div[contains(@class,'status-item')][.//p[normalize-space()='" + status + "']]//input[@type='checkbox' and @value='" + value + "']";
//            WebElement checkbox = wait.waitForClickability(By.xpath(checkboxXpath));
//            if (!checkbox.isSelected()) {
//                // Click the parent label to avoid hidden input issue
//                WebElement parentLabel = checkbox.findElement(By.xpath("./parent::label"));
//                parentLabel.click();
//            }
//        }
//    }

    /**
     * Expands a status card by name (if it's collapsed).
     */
    public void expandStatusCard(String statusName) {
        try {
            // Card header with status label
            String cardHeaderXpath = String.format("//div[contains(@class,'status-card')]//label[normalize-space(text())='%s']", statusName);
            WebElement cardHeader = driver.findElement(By.xpath(cardHeaderXpath));

            // Expand if collapsed (look for expand/collapse button or arrow)
            WebElement toggleIcon = cardHeader.findElement(By.xpath("./ancestor::div[contains(@class,'status-card')]//button[contains(@class,'expand-toggle')]"));
            if (toggleIcon.isDisplayed()) {
                toggleIcon.click();
                System.out.println("✅ Expanded status card: " + statusName);
            }
        } catch (Exception e) {
            System.out.println("⚠️ Could not expand status card for: " + statusName + " (maybe already expanded)");
        }
    }

    /**
     * Marks a single transition checkbox inside a status card.
     */
//    public void markTransitionForStatus(String statusName, String checkboxId) {
//        expandStatusCard(statusName); // ensure expanded first
//
//        try {
//            WebElement checkbox = driver.findElement(By.id(checkboxId));
//            if (!checkbox.isSelected()) {
//                checkbox.click();
//                System.out.println("✅ Checkbox with id '" + checkboxId + "' under '" + statusName + "' selected.");
//            }
//        } catch (Exception e) {
//            System.out.println("❌ Failed to select checkbox with id: " + checkboxId + " under status: " + statusName);
//        }
//    }

    /**
     * Marks multiple transition checkboxes inside a status card.
     */
//    public void markTransitionsForStatus(String statusName, List<String> checkboxIds) {
//        expandStatusCard(statusName); // expand before ticking
//        for (String id : checkboxIds) {
//            markTransitionForStatus(statusName, id);
//        }
//    }


//    /**
//     * Marks multiple transition checkboxes by IDs
//     * @param checkboxIds list of unique HTML ids of the transition checkboxes
//     */
//    public void markTransitionsForStatuses(String statusName, List<String> checkboxIds) {
//        expandStatus(statusName);
//        for (String id : checkboxIds) {
//            markTransitionForStatus(statusName, id);
//        }
//    }

    // ----------------------adding helper method--------

//    private void clickWithRetry(By locator, int retries) {
//        int attempts = 0;
//        while (attempts < retries) {
//            try {
//                WebElement element = driver.findElement(locator);
//                wait.until(ExpectedConditions.elementToBeClickable(element));
//                element.click();
//                return; // success, exit loop
//            } catch (StaleElementReferenceException e) {
//                System.out.println("StaleElementReferenceException caught. Retrying click... Attempt " + (attempts + 1));
//            } catch (Exception e) {
//                System.out.println("Click failed: " + e.getMessage());
//            }
//            attempts++;
//            try {
//                Thread.sleep(500); // short delay before retry
//            } catch (InterruptedException ie) {
//                Thread.currentThread().interrupt();
//            }
//        }
//        throw new RuntimeException("Failed to click element after " + retries + " attempts: " + locator);
//    }

    // --- Step 6: Save configuration ---
    public void saveConfiguration() {
        try {
            wait.waitForClickability(saveConfigBtn).click();
            System.out.println("💾 Configuration saved successfully!");
        } catch (Exception e) {
            System.out.println("❌ Failed to click Save Configuration: " + e.getMessage());
        }
    }
}




