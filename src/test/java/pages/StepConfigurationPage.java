package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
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

    private By confirmationMsg = By.xpath("//*[contains(text(),'Step details have been saved successfully')]");
    private By yesBtn = By.xpath("//span[contains(@class,'mantine-Button-label') and normalize-space(.)='Yes']");
    private By noBtn = By.xpath("//span[contains(@class,'mantine-Button-label') and normalize-space(.)='No']");
    private By saveBtn = By.xpath("//button[normalize-space()='Save']");
    private By tatusesDropdown = By.xpath("//*[@placeholder='Select Status(es)']");
    private By saveButton = By.xpath("//button[normalize-space()='Save']");
    private By statusOptions = By.xpath("//div[contains(@class,'mantine-Card-root')]//p");
    private By transitionSection = By.xpath("//p[text()='Transition']/ancestor::div[contains(@class,'Group-root')]");// Each status like "In Progress", "Completed"
    private By transitionCheckboxes = By.xpath("//label[contains(@class,'Checkbox-label')]"); // e.g., COMPLETED

    public StepConfigurationPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WaitUtils(driver);
    }

    // Hnadle COnfirmation popup
    public void confirmStepConfiguration(boolean continueConfig) {
        wait.waitForVisibility(confirmationMsg);
        if (continueConfig) {
            wait.waitForClickability(yesBtn).click();
        } else {
            wait.waitForClickability(noBtn).click();
        }
    }
    // ----------Select multiple statuses -----------

    public void selectStatuses(List<String> statuses) {
//        By dropdownLocator = By.xpath("//*[@placeholder='Select Status(es)']");
//        WebElement dropdown = wait.waitForClickability(dropdownLocator);
//        dropdown.click();
//
//        for (String status : statuses) {
//            By optionLocator = By.xpath("//div[@role='option' and normalize-space()='" + status + "']");
//            WebElement option = wait.waitForClickability(optionLocator);
//            option.click();
//        }
//        dropdown.sendKeys(Keys.ESCAPE);
//    }
    if (statuses == null || statuses.isEmpty()) return;

    for (String status : statuses) {
        // Open/re-open dropdown
        WebElement dropdown = wait.waitForClickability(tatusesDropdown);
        dropdown.click();

        // Select the option (supports both <div role="option"> and <p> elements)
        By optionLocator = By.xpath(
                "//div[@role='option' and normalize-space()='" + status + "']" +
                        " | //p[normalize-space()='" + status + "']"
        );

        WebElement option = wait.waitForClickability(optionLocator);
        option.click();

        // Give small ESC to close if dropdown stays open (safeguard)
        try {
            dropdown.sendKeys(Keys.ESCAPE);
        } catch (Exception ignored) {}
    }
}

    public void expandAndConfigureStatus(String status, List<String> optionsToCheck) {
        // Expand the status row (click caret/plus button near status)
        By expandIcon = By.xpath("//div[contains(@class,'status-item')]//span[normalize-space()='" + status + "']/ancestor::div[contains(@class,'status-item')]//*[name()='svg' and contains(@class,'tabler-icon-plus')]");
        wait.waitForClickability(expandIcon).click();

        // Now tick checkboxes for this status
        for (String option : optionsToCheck) {
            By checkbox = By.xpath("//label[normalize-space()='" + option + "']/preceding-sibling::input[@type='checkbox']");
            WebElement cb = wait.waitForClickability(checkbox);
            if (!cb.isSelected()) {
                cb.click();
            }
        }
    }

    public WebElement getStatusIcon(String status) {
        String dynamicXpath = "//p[normalize-space()='" + status + "']/preceding::span[contains(@class,'ActionIcon-icon')][1]";
        return driver.findElement(By.xpath(dynamicXpath));
    }

    // Expand a status by clicking its icon
    private void expandStatus(String status) {
        String iconXpath = "//p[normalize-space()='" + status + "']/preceding::span[contains(@class,'ActionIcon-icon')][1]";
        WebElement icon = wait.waitForClickability(By.xpath(iconXpath));
        icon.click();
    }

    private void selectCheckBOxesForStatus(String status, String checkboxLabel) {
        String checkboxXpath = "//div[contains(@class,'status-item')][.//p[normalize-space()='" + status + "']]//label[normalize-space()='" + checkboxLabel + "']/preceding-sibling::input[@type='checkbox']";
        WebElement checkbox = wait.waitForClickability(By.xpath(checkboxXpath));
        if (!checkbox.isSelected()) {
            checkbox.click();
        }
    }
    public void addTransition(String transitionName) {
        By transitionCheckbox = By.xpath("//label[contains(text(),'" + transitionName + "')]/preceding-sibling::input");
        WebElement checkbox = wait.waitForClickability(transitionCheckbox);

        if (!checkbox.isSelected()) {
            checkbox.click();
        }
    }
    // ---------------- Mark Initial State ----------------
    /**
     * Marks one status as Initial State.
     */
//    public void markInitialState(String status) {
////        String xpath = "//div[contains(@class,'status-item')][.//p[normalize-space()='"
////                + status + "']]//label[normalize-space()='Initial State']/preceding-sibling::input[@type='checkbox']";
//        String xpath = "//div[contains(@class,'status-item')][.//p[normalize-space()='"
//                + status + "']]//input[@id='mantine-8o1s9rnjx']";
//
//        WebElement checkbox = wait.waitForClickability(By.xpath(xpath));
//        if (!checkbox.isSelected()) {
//            checkbox.click();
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


    public void markTransitionState(String stateName) {
        String xpath = String.format(
                "//label[normalize-space(text())='%s']/preceding-sibling::div/input[@type='checkbox']",
                stateName);
        WebElement checkbox = driver.findElement(By.xpath(xpath));
        if (!checkbox.isSelected()) {
            checkbox.click();
        }
    }

// ---------------- Full configuration ----------------
    /**
     * Select multiple statuses, mark one Initial, and mark transitions.
     */
//    public void configureStatusesWithTransitions(List<String> statuses, String initialStatus, Map<String, List<String>> transitionsMap) {
//        // Step 1: Select all statuses from dropdown
//        selectStatuses(statuses);
//
//        // Step 2: Mark one as Initial State
//        markInitialState(initialStatus);
//
//        // Step 3: Apply transitions for each status from the map
//        for (Map.Entry<String, List<String>> entry : transitionsMap.entrySet()) {
//            markTransitionState(entry.getKey(), entry.getValue());
//        }
//
//        // Step 4: Save
//        saveConfiguration();
//    }
// -----------------------------------------newly added methods 19-09 --------------------
    /**
     * Ensure the card for the given status is expanded so its checkboxes are visible.
     */
    private void ensureStatusExpanded(String status) {
        String cardXpath = "//div[contains(@class,'mantine-Card-root') and .//p[normalize-space()='" + status + "']]";
        By expandedMarker = By.xpath(cardXpath + "//*[contains(@class,'mantine-Checkbox-root')]");

        if (driver.findElements(expandedMarker).isEmpty()) {
            By expandBtn = By.xpath(cardXpath + "//button[contains(@class,'ActionIcon-root')]");
            WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(expandBtn));
            btn.click();
            wait.until(ExpectedConditions.visibilityOfElementLocated(expandedMarker));
        }
    }

    /**
     * Clicks a checkbox inside the given status card by its visible label text.
     */
    private void clickCheckbox(String status, String checkboxLabel) {
        ensureStatusExpanded(status);

        String checkboxXpath =
                "//div[contains(@class,'mantine-Card-root') and .//p[normalize-space()='" + status + "']]" +
                        "//div[contains(@class,'mantine-Checkbox-root') and .//p[normalize-space()='" + checkboxLabel + "']]" +
                        "//input[@type='checkbox']";

        WebElement checkbox = wait.until(ExpectedConditions.elementToBeClickable(By.xpath(checkboxXpath)));

        if (!checkbox.isSelected()) {
            try {
                checkbox.click();
            } catch (Exception e) {
                ((org.openqa.selenium.JavascriptExecutor) driver).executeScript("arguments[0].click();", checkbox);
            }
        }
    }

    /** Public API for Initial State */
    public void markInitialState(String status) {
        clickCheckbox(status, "Initial State");
    }

//    /** Public API for marking one or more transition checkboxes */
//    public void markTransitionsForStatus(String status, List<String> transitionLabels) {
//        for (String label : transitionLabels) {
//            clickCheckbox(status, label);
//        }
//    }

    // Expand status and tick transition checkboxes by value
    public void markTransitionsForStatus(String status, List<String> transitionValues) {
        // Always expand the status first
        expandStatus(status);

        for (String value : transitionValues) {
            String checkboxXpath = "//div[contains(@class,'status-item')][.//p[normalize-space()='" + status + "']]//input[@type='checkbox' and @value='" + value + "']";
            WebElement checkbox = wait.waitForClickability(By.xpath(checkboxXpath));
            if (!checkbox.isSelected()) {
                // Click the parent label to avoid hidden input issue
                WebElement parentLabel = checkbox.findElement(By.xpath("./parent::label"));
                parentLabel.click();
            }
        }
    }

    // Full workflow: select statuses, expand them, set initial + transition
    public void configureStatuses(List<String> statuses) {
        if (statuses.size() < 2) {
            throw new IllegalArgumentException("At least 2 statuses required (Initial + Transition)");
        }

        // Step 1: Select statuses from dropdown
        selectStatuses(statuses);

        // Step 2: Expand and configure first status → Initial State
        String initialStatus = statuses.get(0);
        expandStatus(initialStatus);
        selectCheckBOxesForStatus(initialStatus, "Initial State");

        // Step 3: Expand and configure second status → Transition State
        String transitionStatus = statuses.get(1);
        expandStatus(transitionStatus);
        selectCheckBOxesForStatus(transitionStatus, "Transition State");
    }


    // Select checkboxes inside the expanded status
    public void selectOptionsForStatus(String status, List<String> options) {
        // First expand the status section
        expandStatus(status);

        // Then select the required checkboxes inside it
        for (String option : options) {
            String checkboxXpath = "//div[contains(@class,'status-item')][.//p[normalize-space()='" + status + "']]//label[normalize-space()='" + option + "']/preceding-sibling::input[@type='checkbox']";
            WebElement checkbox = wait.waitForClickability(By.xpath(checkboxXpath));
            if (!checkbox.isSelected()) {
                checkbox.click();
            }

        }
    }

    public void saveConfiguration() {
        wait.waitForClickability(saveBtn).click();
    }
}
// Select multiple status//*[@placeholder = 'Select Status(es)']
//    public void selectStatuses(List<String> statuses){
//        By statusDropdown = By.xpath("//*[@placeholder='Select Status(es)']");
//        WebElement dropdown = wait.waitForClickability(statusDropdown);
//        dropdown.click();
//
//        for (String status : statuses) {
//            By optionLocator = By.xpath("//div[@role='option' and normalize-space()='" + status + "']");
//            WebElement option = wait.waitForClickability(optionLocator);
//            option.click();
//        }
//            dropdown.sendKeys(Keys.ESCAPE);
//        }
//
//    // Mark one as initial state
//    public void markAsInitialState(String statusName){
//        By initialStateRadio = By.xpath("//tr[.//td[normalize-space()='" + statusName + "']]//input[@type='radio']");
//        wait.waitForClickability(initialStateRadio).click();
//    }
//
//    // Add transition from one status to another
//    public void addTransition(String fromStatus, String toStatus){
//        By dropdownLocator = By.xpath("//tr[.//td[normalize-space()='" + fromStatus + "']]//select");
//        WebElement dropdown = wait.waitForClickability(dropdownLocator);
//        new Select(dropdown).selectByVisibleText(toStatus);
//    }
//    public void saveConfiguration(){
//        wait.waitForClickability(saveBtn).click();
//    }
//
//}

//            public void addTransition (String fromStatus, String toStatus){
//                // Example DOM assumption: transition rows contain dropdowns for "from" and "to"
//                By fromDropdown = By.xpath("//select[@name='fromStatus']");
//                By toDropdown = By.xpath("//select[@name='toStatus']");
//
//                WebElement from = wait.waitForClickability(fromDropdown);
//                from.click();
//                from.findElement(By.xpath(".//option[normalize-space()='" + fromStatus + "']")).click();
//
//                WebElement to = wait.waitForClickability(toDropdown);
//                to.click();
//                to.findElement(By.xpath(".//option[normalize-space()='" + toStatus + "']")).click();
//
//                // If there is an "Add Transition" button, handle it here
//                By addTransitionBtn = By.xpath("//button[normalize-space()='Add Transition']");
//                if (driver.findElements(addTransitionBtn).size() > 0) {
//                    wait.waitForClickability(addTransitionBtn).click();




