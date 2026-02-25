
package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.WaitUtils;

import java.time.Duration; // Explicitly adding Duration if needed for wait calls
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

import static java.lang.Thread.sleep; // Static import for sleep

/**
 * Page Object for configuring Parallel Workflows.
 * Extends WFConfigurationPage to inherit common functionality like adding
 * steps,
 * publishing, etc., while allowing for parallel-specific overrides or new
 * methods.
 */
public class WFConfigurationParallelPage extends WFConfigurationPage {

    public WFConfigurationParallelPage(WebDriver driver) {
        super(driver);
    }

    // Locators specific to Parallel (or robust locators provided by user)
    private By stepTitle = By.cssSelector("input[data-path='name']");
    private By stepDesc = By.cssSelector("textarea[data-path='description']");
    private By approvalConditionInput = By.cssSelector("input[data-path='assignmentPolicy']");
    private By assigneeTypeGroupRadio = By.xpath("//button[@name='assigneeType' and .//p[text()='Group']]");
    private By assigneeTypeUserRadio = By.xpath("//button[@name='assigneeType' and .//p[text()='Assignee(s)']]");
    private By assigneeInput = By.xpath("//input[contains(@placeholder, 'Select Assignee')]"); // Fallback or strict ID
                                                                                               // if static
    // Based on snippet: id="mantine-cmnrap6ay" but IDs are usually dynamic.
    // Snippet shows Wrapper has class mantine-Select-wrapper.
    // Let's use the placeholder "Select Assignee(s)" which is common.

    private By initialStepCheckbox = By.cssSelector("input[data-path='isInitialStep']");
    private By initialStepLabel = By.xpath("//label[.//p[text()='Initial Step']]");

    public void addStepParallel(String stepName, String description, String approvalCondition, String assigneeType,
            List<String> assignees, boolean isInitialStep) throws InterruptedException {
        System.out.println("\n📝 FILLING PARALLEL STEP DETAILS:");
        System.out.println("  Title: " + stepName);
        System.out.println("  Type: " + assigneeType);

        WebDriverWait explicitWait = new WebDriverWait(driver, java.time.Duration.ofSeconds(15));
        WaitUtils waitUtils = new WaitUtils(driver);

        // 1. Title
        WebElement titleField = explicitWait.until(ExpectedConditions.elementToBeClickable(stepTitle));
        titleField.click();
        titleField.clear();
        titleField.sendKeys(stepName);

        // 2. Description
        WebElement descField = explicitWait.until(ExpectedConditions.elementToBeClickable(stepDesc));
        descField.click();
        descField.clear();
        descField.sendKeys(description);

        // 3. Approval Condition
        // Logic to click parent if input is hidden/not interactive
        WebElement approvalInput = explicitWait
                .until(ExpectedConditions.presenceOfElementLocated(approvalConditionInput));
        try {
            // Try clicking the input directly first
            approvalInput.click();
        } catch (Exception e) {
            // Find parent div which is likely the visible trigger
            try {
                WebElement parent = approvalInput
                        .findElement(By.xpath("./ancestor::div[contains(@class,'mantine-Select-wrapper')]"));
                parent.click();
            } catch (Exception ex) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", approvalInput);
            }
        }

        // Backup: Send Enter to toggle if above clicks were just focus
        try {
            approvalInput.sendKeys(Keys.ENTER);
        } catch (Exception e) {
            /* ignore */ }

        Thread.sleep(500);

        // Select option from dropdown
        // Robust strategy: Wait, then Click or JS Click
        By optionLocator = By.xpath("//div[@role='option']//span[normalize-space()='" + approvalCondition + "']");
        try {
            waitUtils.clickWhenReady(optionLocator);
        } catch (Exception e) {
            System.out.println("   Normal click failed for option '" + approvalCondition + "', trying JS...");
            // Use a more generic locator if specific text fails, but here we assume text is
            // correct
            // Try finding the option container if just the span isn't clickable
            By fallbackOption = By
                    .xpath("//div[@role='option'][.//span[normalize-space()='" + approvalCondition + "']]");
            try {
                WebElement option = driver.findElement(fallbackOption);
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", option);
            } catch (Exception ex) {
                // Extreme fallback: Type and Enter if applicable, or throw
                System.err.println("Failed to select Approval Condition with JS: " + ex.getMessage());
                throw ex;
            }
        }

        // 4. Assignee Type
        // Wait for the group container to be ready
        Thread.sleep(500);
        if ("Group".equalsIgnoreCase(assigneeType)) {
            waitUtils.clickWhenReady(assigneeTypeGroupRadio);
        } else {
            // For User/Assignee(s)
            WebElement userRadio = explicitWait
                    .until(ExpectedConditions.presenceOfElementLocated(assigneeTypeUserRadio));
            // Check state using aria-checked or class
            if (!"true".equals(userRadio.getAttribute("aria-checked"))) {
                try {
                    userRadio.click();
                } catch (Exception e) {
                    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", userRadio);
                }
            }
        }

        // 5. Assignees
        // Loop through list
        for (String assignee : assignees) {
            WebElement input = explicitWait.until(ExpectedConditions.elementToBeClickable(assigneeInput));
            try {
                // Ensure input is focused/cleared
                input.click();
                input.sendKeys(Keys.CONTROL + "a");
                input.sendKeys(Keys.BACK_SPACE);

                input.sendKeys(assignee);
                Thread.sleep(2000); // Give plenty of time for server-side search to populate

                // Robust dropdown option locator
                By dropdownOption = By.xpath("//div[@role='option' and contains(., '" + assignee + "')]");

                boolean clicked = false;
                try {
                    // specific wait for this option
                    WebElement option = explicitWait
                            .until(ExpectedConditions.visibilityOfElementLocated(dropdownOption));
                    // Try clicking
                    try {
                        option.click();
                    } catch (Exception clickEx) {
                        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", option);
                        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", option);
                    }
                    clicked = true;
                } catch (Exception e) {
                    System.out.println("   Clicking option failed for " + assignee
                            + " (Element not found or not clickable). Trying Enter...");
                    input.sendKeys(Keys.ENTER);
                    clicked = true; // Attempted
                }

                // Verify selection (Wait for Token/Pill)
                if (clicked) {
                    // Locator for the selected token/pill
                    By assigneeToken = By.xpath(
                            "//div[contains(@class, 'mantine-MultiSelect-value') or contains(@class, 'mantine-Pill-root')]//span[contains(., '"
                                    + assignee + "')]");
                    try {
                        explicitWait.until(ExpectedConditions.visibilityOfElementLocated(assigneeToken));
                        System.out.println("   ✓ Assignee verified: " + assignee);
                    } catch (Exception e) {
                        System.out.println(
                                "   ⚠️ Warning: Assignee token not found for " + assignee + ". Retrying selection...");
                        // Retry: Type and Enter again
                        input.sendKeys(assignee);
                        Thread.sleep(500);
                        input.sendKeys(Keys.ENTER);
                    }
                }

            } catch (Exception e) {
                System.err.println("Error adding assignee: " + assignee);
            }
            Thread.sleep(500);
        }

        // Final check: Click outside to close any open dropdowns or trigger validation
        driver.findElement(By.tagName("body")).click();
        Thread.sleep(500);

        // 6. Initial Step
        if (isInitialStep) {
            // Checkbox often hidden, click label
            WebElement label = explicitWait.until(ExpectedConditions.elementToBeClickable(initialStepLabel));
            WebElement input = driver.findElement(initialStepCheckbox);
            if (!input.isSelected()) {
                // Scroll into view to be safe
                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", label);
                try {
                    label.click();
                } catch (Exception e) {
                    System.out.println("   Standard click intercepted on Initial Step, using JS...");
                    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", label);
                }
            }
        }

        // Save
        By saveButton = By.xpath("//button[.//span[normalize-space()='Save']]");
        waitUtils.clickWhenReady(saveButton);
        System.out.println("   Clicked 'Save' button");

        // Handle Step Configuration Confirmation ("Step details have been saved
        // successfully")
        // Handle Step Configuration Confirmation ("Step details have been saved
        // successfully")
        // Duplicate logic removed. Handled in Test class.
        // Wait for potential modal processing if needed, but here we just return
        // control.
        Thread.sleep(1000);

        Thread.sleep(1000);
    }

    // Override to wait for Paralle-specific elements
    @Override
    public void waitForConfigPageToLoad() {
        try {
            WebDriverWait fluentWait = new WebDriverWait(driver, Duration.ofSeconds(30));
            // In Parallel, we look for the Start node or Add Step button
            fluentWait.until(ExpectedConditions.or(
                    ExpectedConditions.visibilityOfElementLocated(By
                            .xpath("//button[.//span[normalize-space()='Add Step'] or normalize-space()='Add Step']")),
                    ExpectedConditions.visibilityOfElementLocated(
                            By.xpath("//div[contains(@class, 'react-flow__node')]//p[normalize-space()='Start']"))));
            System.out.println("  ✓ Parallel Workflow configuration page loaded");
        } catch (Exception e) {
            throw new RuntimeException("Parallel Workflow configuration page did not load: " + e.getMessage(), e);
        }
    }

    public void addStepInParallel(String stepName, String description, String approvalCondition, String assigneeType,
            List<String> assignees, boolean isInitialStep) throws InterruptedException {
        System.out.println("\n🔹 Adding Parallel Step using 'Add Step' button...");

        // 1. Click "Add Step" button (Parallel specific logic)
        // Check if button exists on top/header or if we need to interact with node
        // User said: "we will have a 'Add Step' button we just need to click on add
        // step"
        By addStepBtnLocator = By
                .xpath("//button[.//span[normalize-space()='Add Step'] or normalize-space()='Add Step']");
        WaitUtils waitUtils = new WaitUtils(driver);

        if (driver.findElements(addStepBtnLocator).isEmpty()) {
            // Fallback: If no button visible, maybe we need to select Start Node first?
            System.out.println("   'Add Step' button not found. Selecting Start Node...");
            By startNodeLocator = By.xpath("//div[contains(@class, 'react-flow__node')]//p[normalize-space()='Start']");
            driver.findElement(startNodeLocator).click();
            Thread.sleep(500);
        }

        waitUtils.clickWhenReady(addStepBtnLocator);
        System.out.println("   Clicked 'Add Step' button");

        Thread.sleep(1000); // Wait for Modal

        // 2. Fill details using the new locator strategy specific to Parallel
        // (User mentioned filling title, desc, approval, assignee)
        addStepParallel(stepName, description, approvalCondition, assigneeType, assignees, isInitialStep);
    }

    // Reuse existing create6ParallelSteps but updated to use NEW addStepInParallel
    public void create6ParallelSteps() throws InterruptedException {
        int numberOfSteps = 6;
        for (int i = 1; i <= numberOfSteps; i++) {
            System.out.println("\n--- Adding Parallel Step #" + i + " ---");
            String stepTitle = "Par_Step_" + i;
            String stepDesc = "Desc " + i;
            String assigneeType = "Assignee(s)";
            List<String> assignees = List.of("Arshad Iqubal", "Rohan Patel");

            // For Parallel, we just click Add Step for each new step (assuming they are
            // independent or subsequent)
            // User did not specify linking logic, just "configure steps".
            boolean isInitial = (i == 1);
            // Approval Condition options are "Any" or "All" as per user snippet.
            addStepInParallel(stepTitle, stepDesc, "Any", assigneeType, assignees, isInitial);

            Thread.sleep(1000);
        }
    }

    /**
     * Configure statuses for a parallel workflow step
     * Selects statuses from dropdown, expands cards, and marks checkboxes
     */
    public void configureStatusesForStep(List<String> statusesToSelect) throws InterruptedException {
        System.out.println("\n=== CONFIGURING STATUSES ===");
        WebDriverWait explicitWait = new WebDriverWait(driver, Duration.ofSeconds(15));
        WaitUtils waitUtils = new WaitUtils(driver);

        Thread.sleep(2000); // Wait for status page to load

        // Try multiple locator strategies for the status dropdown
        By statusDropdown = null;
        WebElement dropdown = null;

        System.out.println("🔍 Locating status dropdown...");

        // Strategy 1: Placeholder
        try {
            statusDropdown = By.xpath("//*[@placeholder='Select Status(es)']");
            dropdown = explicitWait.until(ExpectedConditions.presenceOfElementLocated(statusDropdown));
            System.out.println("✓ Found dropdown using placeholder");
        } catch (Exception e1) {
            System.out.println("✗ Placeholder locator failed");

            // Strategy 2: Using the description text nearby
            try {
                statusDropdown = By.xpath("//p[contains(text(), 'Select statuses to configure')]/following::input[1]");
                dropdown = explicitWait.until(ExpectedConditions.presenceOfElementLocated(statusDropdown));
                System.out.println("✓ Found dropdown using description text");
            } catch (Exception e2) {
                System.out.println("✗ Description text locator failed");

                // Strategy 3: Generic mantine Select input
                try {
                    statusDropdown = By.xpath(
                            "//input[contains(@class, 'mantine-MultiSelect-input') or contains(@class, 'mantine-Select-input')]");
                    dropdown = explicitWait.until(ExpectedConditions.presenceOfElementLocated(statusDropdown));
                    System.out.println("✓ Found dropdown using mantine class");
                } catch (Exception e3) {
                    throw new RuntimeException("Could not locate status dropdown");
                }
            }
        }

        // Select each status from dropdown
        for (String status : statusesToSelect) {
            System.out.println("\n  📌 Selecting status: " + status);

            // Always click dropdown to ensure it's open and fresh
            try {
                // Re-find dropdown element to avoid stale element reference
                dropdown = explicitWait.until(ExpectedConditions.presenceOfElementLocated(statusDropdown));

                // Scroll dropdown into view
                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});",
                        dropdown);
                Thread.sleep(300);

                // Click to open
                try {
                    dropdown.click();
                    System.out.println("  ✓ Clicked dropdown");
                } catch (Exception clickEx) {
                    // Fallback to JS click
                    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", dropdown);
                    System.out.println("  ✓ Clicked dropdown (JS)");
                }

                // Wait for options to appear
                explicitWait.until(ExpectedConditions.presenceOfElementLocated(By.xpath("//div[@role='option']")));
                Thread.sleep(800);
            } catch (Exception e) {
                System.out.println("  ⚠️ Could not open dropdown: " + e.getMessage());
                throw new RuntimeException("Failed to open status dropdown", e);
            }

            // DEBUG: Print all available options
            try {
                List<WebElement> availableOptions = driver.findElements(By.xpath("//div[@role='option']"));
                if (status.equals("Open") || availableOptions.size() < 10) {
                    System.out.println("    DEBUG: Available options (" + availableOptions.size() + "):");
                    for (WebElement opt : availableOptions) {
                        System.out.println("      - '" + opt.getText().trim() + "'");
                    }
                }
            } catch (Exception e) {
                System.out.println("    DEBUG: Could not list options");
            }

            // Find and click option with improved locator
            // Handle multi-word statuses like "In Progress"
            By optionLocator = By.xpath(
                    "//div[@role='option'][contains(translate(., 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), '"
                            + status.toLowerCase() + "')]");

            try {
                WebElement option = explicitWait.until(ExpectedConditions.elementToBeClickable(optionLocator));
                // Scroll to it
                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'nearest'});", option);
                Thread.sleep(300);

                try {
                    option.click();
                    System.out.println("  ✓ Selected: " + status);
                } catch (Exception clickEx) {
                    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", option);
                    System.out.println("  ✓ Selected (JS): " + status);
                }
            } catch (Exception e) {
                System.out.println("  ❌ Failed to select '" + status + "': " + e.getMessage());
                // Try alternate locator with exact text match
                try {
                    By exactLocator = By.xpath("//div[@role='option' and normalize-space(text())='" + status + "']");
                    WebElement option = driver.findElement(exactLocator);
                    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", option);
                    System.out.println("  ✓ Selected (fallback): " + status);
                } catch (Exception ex) {
                    System.out.println("  ❌ All selection attempts failed for: " + status);
                }
            }
            Thread.sleep(700);
        }

        // Close dropdown
        driver.switchTo().activeElement().sendKeys(Keys.ESCAPE);
        Thread.sleep(800);

        // STEP 1: Expand ALL status cards first (so all are visible)
        System.out.println("\n  📂 Expanding all status cards...");
        for (String status : statusesToSelect) {
            By cardLocator = By.xpath(
                    "//div[contains(@class,'mantine-Card-root') and .//p[normalize-space()='" + status + "']]");
            try {
                WebElement card = driver.findElement(cardLocator);
                WebElement expandBtn = card.findElement(By.xpath(".//button[contains(@class,'ActionIcon-root')]"));

                // Check if already expanded (optional, but good practice)
                String ariaExpanded = expandBtn.getAttribute("aria-expanded");
                if (!"true".equals(ariaExpanded)) {
                    expandBtn.click();
                    System.out.println("    ✓ Expanded card for: " + status);
                    Thread.sleep(600);
                } else {
                    System.out.println("    - Already expanded: " + status);
                }
            } catch (Exception e) {
                System.out.println("    ⚠️ Could not expand card for: " + status + " (" + e.getMessage() + ")");
            }
        }
        Thread.sleep(800); // Increased wait for cards to fully expand

        // STEP 2: Mark 'Initial State' checkbox in the FIRST status card only
        System.out.println("\n  ⭐ Marking 'Initial State' checkbox in first status card...");
        if (!statusesToSelect.isEmpty()) {
            String firstStatus = statusesToSelect.get(0);
            By cardLocator = By.xpath(
                    "//div[contains(@class,'mantine-Card-root') and .//p[normalize-space()='" + firstStatus + "']]");
            try {
                WebElement card = driver.findElement(cardLocator);

                // Find all checkboxes in the card
                List<WebElement> checkboxOptions = card
                        .findElements(By.xpath(".//div[contains(@class, 'mantine-Checkbox-root')]"));
                System.out.println(
                        "    Found " + checkboxOptions.size() + " checkbox options in '" + firstStatus + "' card");

                if (checkboxOptions.isEmpty()) {
                    System.out.println("    ⚠️ No checkboxes found in '" + firstStatus + "' card");
                } else {
                    // Look specifically for "Initial State" checkbox
                    boolean initialStateFound = false;
                    for (WebElement option : checkboxOptions) {
                        try {
                            WebElement label = option.findElement(By.xpath(".//label"));
                            String labelText = label.getText().trim();
                            WebElement checkbox = option.findElement(By.xpath(".//input[@type='checkbox']"));

                            System.out.println(
                                    "      - Checkbox: '" + labelText + "' (selected: " + checkbox.isSelected() + ")");

                            // Look specifically for "Initial State" checkbox
                            if (labelText.equalsIgnoreCase("Initial State")) {
                                if (!checkbox.isSelected()) {
                                    ((JavascriptExecutor) driver)
                                            .executeScript("arguments[0].scrollIntoView({block: 'center'});", checkbox);
                                    Thread.sleep(200);
                                    try {
                                        checkbox.click();
                                        System.out.println("      ✓ Marked 'Initial State' checkbox");
                                    } catch (Exception clickEx) {
                                        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", checkbox);
                                        System.out.println("      ✓ Marked 'Initial State' checkbox (JS)");
                                    }
                                    Thread.sleep(300);
                                } else {
                                    System.out.println("      ✓ 'Initial State' already checked");
                                }
                                initialStateFound = true;
                                break;
                            }
                        } catch (Exception e) {
                            System.out.println("      ⚠️ Error reading checkbox: " + e.getMessage());
                        }
                    }

                    if (!initialStateFound) {
                        System.out
                                .println("    ❌ Could not find 'Initial State' checkbox in '" + firstStatus + "' card");
                    }
                }
            } catch (Exception e) {
                System.out.println("    ❌ Error processing first status card: " + e.getMessage());
            }
        }
        Thread.sleep(500);

        // STEP 3: Mark ALL transition checkboxes in the FIRST status card only
        System.out.println("\n  🔗 Marking ALL transition checkboxes in first status card...");
        if (!statusesToSelect.isEmpty()) {
            int i = 0;
            String firstStatus = statusesToSelect.get(0);
            System.out.println("  Processing card: '" + firstStatus + "'");

            // Find the card for first status (already expanded from STEP 1)
            By cardLocator = By.xpath(
                    "//div[contains(@class,'mantine-Card-root') and .//p[normalize-space()='" + firstStatus + "']]");
            try {
                WebElement card = driver.findElement(cardLocator);

                // Find transition checkboxes in the CheckboxGroup (expanded area)
                List<WebElement> transitionCheckboxes = card.findElements(
                        By.xpath(".//div[contains(@class,'mantine-CheckboxGroup-root')]//input[@type='checkbox']"));

                System.out.println("    Found " + transitionCheckboxes.size() + " transition checkboxes");

                if (transitionCheckboxes.isEmpty()) {
                    System.out.println("    ⚠️ No transition checkboxes found");
                } else {
                    // Mark ALL transition checkboxes
                    int checkedCount = 0;
                    for (WebElement checkbox : transitionCheckboxes) {
                        try {
                            // Get the label for this checkbox
                            String checkboxId = checkbox.getAttribute("id");
                            WebElement label = card.findElement(By.xpath(".//label[@for='" + checkboxId + "']"));
                            String labelText = label.getText().trim();

                            if (!checkbox.isSelected()) {
                                ((JavascriptExecutor) driver)
                                        .executeScript("arguments[0].scrollIntoView({block: 'center'});", checkbox);
                                Thread.sleep(200);
                                try {
                                    checkbox.click();
                                    System.out.println("      ✓ Checked transition: " + labelText);
                                } catch (Exception clickEx) {
                                    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", checkbox);
                                    System.out.println("      ✓ Checked transition (JS): " + labelText);
                                }
                                checkedCount++;
                                Thread.sleep(300);
                            } else {
                                System.out.println("      - Already checked: " + labelText);
                                checkedCount++;
                            }
                        } catch (Exception e) {
                            System.out.println("      ⚠️ Error processing checkbox: " + e.getMessage());
                        }
                    }

                    System.out.println("    ✅ Total " + checkedCount + " transition checkboxes marked");
                }
            } catch (Exception e) {
                System.out.println("    ❌ Error processing first status card: " + e.getMessage());
            }
        }
        Thread.sleep(500);

        // Save the configuration
        By saveBtn = By
                .xpath("//button[normalize-space()='Save' and not(ancestor::div[contains(@style,'display: none')])]");
        WebElement saveButton = explicitWait.until(ExpectedConditions.elementToBeClickable(saveBtn));
        saveButton.click();
        System.out.println("  💾 Configuration Saved");
        Thread.sleep(1000);
    }

    /**
     * Add a single transition between available steps and statuses
     */
    public void addTransition() throws InterruptedException {
        System.out.println("\n📌 Adding dynamic transition...");
        WebDriverWait explicitWait = new WebDriverWait(driver, Duration.ofSeconds(15));

        // Click "Add Transition" button (using robust Plus menu finder if strictly
        // separate button not found,
        // or just use clickPlusButtonOption directly if it's consistently in the menu)
        // Given the pattern with Split/Merge, it's safer to check both or assume Plus
        // menu.
        // Let's try to find identifying button first, if not use Plus menu.

        // 1. Try Global Toolbar Button first
        if (tryClickGlobalButton("Add Transition")) {
            System.out.println("  ✓ Clicked 'Add Transition' from Global Toolbar");
        } else {
            // 2. Fallback to Context Menu (Plus Button)
            try {
                clickPlusButtonOption("Add Transition");
            } catch (Exception e) {
                // Fallback to old button style if it's a standalone button outside the plus
                // menu
                try {
                    By addTransitionBtn = By.xpath("//button[contains(., 'Add Transition')]");
                    WebElement transBtn = explicitWait.until(ExpectedConditions.elementToBeClickable(addTransitionBtn));
                    transBtn.click();
                } catch (Exception ex) {
                    throw new RuntimeException(
                            "Could not find 'Add Transition' button in Plus menu or as standalone: " + e.getMessage());
                }
            }
        }
        System.out.println("  ✓ Clicked 'Add Transition' button");
        Thread.sleep(1000);

        // 1. Select any "From Step"
        selectAnyFromDropdown("From Step");

        // 2. Select any "Trigger Status(es)"
        selectAnyFromDropdown("Trigger Status(es)");

        // Escape from Trigger Status dropdown if it stays open (it's often a
        // MultiSelect)
        try {
            driver.switchTo().activeElement().sendKeys(Keys.ESCAPE);
        } catch (Exception e) {
        }
        Thread.sleep(500);

        // 3. Select any "To Step"
        selectAnyFromDropdown("To Step");

        // 4. Click "Save" button in the transition popup
        clickSaveInModal();
    }

    /**
     * Finds and clicks a specific option from any available "+" button menu
     * Iterates through buttons until the option is found
     */
    public void clickPlusButtonOption(String optionName) throws InterruptedException {
        System.out.println("\n🔍 Searching for '" + optionName + "' option in plus menus...");
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));

        // Find all plus buttons
        By edgeLabelButtons = By.cssSelector(
                "div.react-flow__edgelabel-renderer div.mantine-Group-root button[aria-haspopup='dialog']");
        try {
            wait.until(ExpectedConditions.presenceOfAllElementsLocatedBy(edgeLabelButtons));
        } catch (Exception e) {
            System.out.println("  ⚠️ No plus buttons found on canvas");
            throw new RuntimeException("No plus buttons found");
        }

        List<WebElement> buttons = driver.findElements(edgeLabelButtons);
        System.out.println("  Found " + buttons.size() + " plus buttons. Checking each...");

        // Sort buttons (optional, but good for deterministic behavior)
        // For efficiency, we might want to try valid looking ones first?
        // Let's just iterate.

        boolean found = false;

        for (int i = 0; i < buttons.size(); i++) {
            WebElement btn = buttons.get(i);
            try {
                // Scroll and Click

                // CRITICAL FIX: Skip buttons that have text content (likely transition labels
                // like "Any", "Done")
                // We only want the "+" button which is usually icon-only or empty text.
                String btnText = btn.getText().trim();
                if (!btnText.isEmpty()) {
                    // System.out.println(" Skipping button with text: '" + btnText + "' (likely a
                    // transition label)");
                    continue;
                }

                ((JavascriptExecutor) driver)
                        .executeScript("arguments[0].scrollIntoView({behavior: 'instant', block: 'center'});", btn);
                Thread.sleep(200);

                try {
                    btn.click();
                } catch (Exception e) {
                    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
                }

                Thread.sleep(500); // Wait for menu

                // Check if option exists
                By optionLocator = By.xpath("//button[normalize-space()='" + optionName
                        + "' or .//span[normalize-space()='" + optionName + "']]");

                if (driver.findElements(optionLocator).size() > 0 && driver.findElement(optionLocator).isDisplayed()) {
                    System.out.println("  ✓ Found '" + optionName + "' in button #" + (i + 1));
                    WebElement option = driver.findElement(optionLocator);
                    try {
                        option.click();
                    } catch (Exception e) {
                        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", option);
                    }
                    found = true;
                    break;
                } else {
                    // Close menu (click button again or escape)
                    driver.switchTo().activeElement().sendKeys(Keys.ESCAPE);
                    Thread.sleep(300);
                }

            } catch (Exception e) {
                System.out.println("  ⚠️ Error checking button #" + (i + 1) + ": " + e.getMessage());
            }
        }

        if (!found) {
            throw new RuntimeException("Option '" + optionName + "' not found in any plus button menu");
        }
    }

    /**
     * Add a Merge between available steps
     * Uses provided HTML structure for validation
     */
    public void addMerge(int stepsToMergeCount) throws InterruptedException {
        System.out.println("\n📌 Adding dynamic merge for " + stepsToMergeCount + " steps...");

        if (tryClickGlobalButton("Add Merge")) {
            System.out.println("  ✓ Clicked 'Add Merge' from Global Toolbar");
        } else {
            clickPlusButtonOption("Add Merge");
        }

        // 1. Select "Merge Condition"
        selectOptionsFromDropdown("Merge Condition", 1);

        // 2. Select "Steps to Merge"
        selectOptionsFromDropdown("Steps to Merge", stepsToMergeCount); // Multi-select?

        // Escape if needed
        try {
            driver.switchTo().activeElement().sendKeys(Keys.ESCAPE);
        } catch (Exception e) {
        }

        // 3. Click "Save" button
        clickSaveInModal();
    }

    private void clickSaveInModal() throws InterruptedException {
        WebDriverWait explicitWait = new WebDriverWait(driver, Duration.ofSeconds(10));
        By saveBtnLocator = By.xpath(
                "//div[contains(@class, 'mantine-Modal') or contains(@class, 'mantine-Popover')]//button[.//span[normalize-space()='Save']]");
        WebElement saveBtn = explicitWait.until(ExpectedConditions.elementToBeClickable(saveBtnLocator));
        saveBtn.click();
        System.out.println("  💾 Configuration saved");
        Thread.sleep(1000);
    }

    /**
     * Add a Parallel Split using specific step and status names.
     * Based on HTML structure with placeholders: "Select Step", "Select
     * Status(es)", "Select Steps".
     */
    public void addParallelSplit(String fromStep, java.util.List<String> triggerStatuses,
            java.util.List<String> nextSteps) throws InterruptedException {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        // 1. Click Add Parallel Split
        if (!tryClickGlobalButton("Add Parallel Split")) {
            clickPlusButtonOption("Add Parallel Split");
        }

        // 2. Select From Step
        selectOptionFromDropdown("From Step", fromStep);
        Thread.sleep(800); // Wait for UI reaction

        // 3. Select Trigger Status(es)
        selectMultipleOptionsFromDropdown("Trigger Status(es)", triggerStatuses);
        Thread.sleep(800); // Wait for UI reaction

        // 4. Select Next Parallel Step(s)
        selectMultipleOptionsFromDropdown("Next Parallel Step(s)", nextSteps);
        // Thread.sleep(800); // Wait for UI reaction

        // 5. Save
        clickSaveInModal();
    }

    /**
     * Helper overload for backward compatibility (no exclusions)
     */
    private List<String> selectOptionsFromDropdown(String labelText, int count) throws InterruptedException {
        return selectOptionsFromDropdown(labelText, count, new java.util.ArrayList<>());
    }

    /**
     * Helper method to select multiple options from a Mantine dropdown by label
     * (Dynamic Selection)
     * Returns list of selected values.
     * 
     * @param labelText    The label of the dropdown field.
     * @param count        The number of options to select.
     * @param excludeItems A list of option text values to exclude from selection.
     * @return A list of the text values of the options that were selected.
     */
    private List<String> selectOptionsFromDropdown(String labelText, int count, List<String> excludeItems)
            throws InterruptedException {
        System.out.println("  Selecting " + count + " option(s) for '" + labelText + "' excluding: " + excludeItems);
        WebDriverWait explicitWait = new WebDriverWait(driver, Duration.ofSeconds(15));
        List<String> selectedValues = new java.util.ArrayList<>();

        // Locate the input field using the label or placeholder
        By inputLocator;
        if (labelText.equalsIgnoreCase("From Step")) {
            inputLocator = By.xpath("//input[@placeholder='Select Step']");
        } else if (labelText.equalsIgnoreCase("Trigger Status(es)")) {
            inputLocator = By.xpath("//input[@placeholder='Select Status(es)']");
        } else if (labelText.equalsIgnoreCase("Next Parallel Step(s)")) {
            inputLocator = By.xpath("//input[@placeholder='Select Steps']");
        } else {
            inputLocator = By.xpath("//div[label[normalize-space()='" + labelText
                    + "']]//input | //input[@placeholder='" + labelText + "']");
        }

        // Wait for it to be enabled
        try {
            WebElement input = explicitWait.until(ExpectedConditions.visibilityOfElementLocated(inputLocator));
            explicitWait.until(d -> !Boolean.parseBoolean(input.getAttribute("disabled"))
                    && !"true".equals(input.getAttribute("data-disabled")));
        } catch (Exception e) {
            System.out.println("  ⚠️ Timeout waiting for '" + labelText + "' to be enabled, continuing anyway");
        }

        for (int i = 0; i < count; i++) {
            // Re-find input element for each iteration to avoid stale references
            WebElement input = null;
            try {
                // Ensure dropdown is open
                boolean isDropdownOpen = !driver.findElements(By.xpath("//div[@role='option']")).isEmpty();
                if (!isDropdownOpen) {
                    input = explicitWait.until(ExpectedConditions.presenceOfElementLocated(inputLocator));
                    // Scroll into view
                    ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});",
                            input);
                    Thread.sleep(500);
                    // Click to open dropdown
                    try {
                        input.click();
                    } catch (Exception clickEx) {
                        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", input);
                    }
                    Thread.sleep(1000);
                }
            } catch (Exception e) {
                System.out.println("    ❌ Could not find/click input for: " + labelText);
                throw new RuntimeException("Failed to interact with dropdown: " + labelText, e);
            }

            // Wait for options to appear
            try {
                explicitWait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//div[@role='option']")));
            } catch (Exception e) {
                System.out.println("    ⚠️ No options appeared for: " + labelText);
            }

            // Locator for available options (all options in DOM)
            List<WebElement> options = driver
                    .findElements(By.xpath("//div[@role='option' and not(@data-disabled='true')]"));

            if (options.isEmpty()) {
                System.out.println("    ⚠️ No options found in DOM for: " + labelText);
                break;
            }

            // Find valid options to select (unselected and NOT excluded)
            List<WebElement> validOptions = new java.util.ArrayList<>();
            for (WebElement opt : options) {
                try {
                    // Check if already selected
                    String ariaSelected = opt.getAttribute("aria-selected");
                    boolean isSelected = "true".equals(ariaSelected)
                            || "true".equals(opt.getAttribute("data-selected"));
                    String text = opt.getAttribute("textContent").trim();

                    if (!text.isEmpty() && !isSelected && !excludeItems.contains(text)) {
                        validOptions.add(opt);
                    }
                } catch (Exception e) {
                }
            }

            if (validOptions.isEmpty()) {
                System.out.println("    ⚠️ No valid/unselected/non-excluded options found for: " + labelText);
                break;
            }

            // Pick the first valid option
            WebElement option = validOptions.get(0);
            String selectedVal = option.getAttribute("textContent").trim();
            System.out.println("    ✓ Selecting option #" + (i + 1) + ": " + selectedVal);

            try {
                // Try scrolling first
                ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'nearest'});", option);
                Thread.sleep(200);

                // Try standard click if visible
                if (option.isDisplayed()) {
                    option.click();
                } else {
                    // Force JS click if hidden/virtualized
                    System.out.println("      (Option hidden, using JS click)");
                    ((JavascriptExecutor) driver).executeScript("arguments[0].click();", option);
                }
                selectedValues.add(selectedVal);
            } catch (Exception e) {
                System.out.println("      ⚠️ Standard/JS click failed, trying deeper JS click...");
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", option);
                selectedValues.add(selectedVal); // Assume success for tracking?
            }
            Thread.sleep(500);
        }

        // Final escape to close dropdown if multi-select
        try {
            driver.switchTo().activeElement().sendKeys(Keys.ESCAPE);
        } catch (Exception e) {
            // Ignore if escape fails
        }
        Thread.sleep(500);
        return selectedValues;
    }

    private void selectAnyFromDropdown(String labelText) throws InterruptedException {
        selectOptionsFromDropdown(labelText, 1);
    }

    /**
     * Configure dynamic transitions for parallel steps
     */
    public void configureTransitions(int count) throws InterruptedException {
        System.out.println("\n=== DYNAMIC TRANSITION CONFIGURATION (" + count + " transitions) ===");
        Thread.sleep(2000);

        for (int i = 1; i <= count; i++) {
            try {
                addTransition();
            } catch (Exception e) {
                System.out.println("Error adding dynamic transition #" + i + ": " + e.getMessage());
            }
        }
        System.out.println("Transitions configuration complete");
    }

    /**
     * Click Discard Draft / Cancel button to exit configuration without saving
     * Handles confirmation popup if it appears
     */
    public void clickDiscardDraft() throws InterruptedException {
        System.out.println("\n=== DISCARDING DRAFT ===");
        WebDriverWait explicitWait = new WebDriverWait(driver, Duration.ofSeconds(10));

        try {
            // Try to find Cancel/Discard button - PRIORITIZE explicit class/text from user
            By cancelBtnLocator = By
                    // .xpath("//button[.//span[normalize-space()='Discard Draft' or
                    // contains(@class, 'm_811560b9')]]");
                    .xpath("//span[contains(text(), 'Discard')]");

            // Fallback if specific one not found
            if (driver.findElements(cancelBtnLocator).size() == 0) {
                cancelBtnLocator = By
                        .xpath("//button[normalize-space()='Cancel' or normalize-space()='Discard Draft']");
            }

            WebElement cancelBtn = explicitWait.until(ExpectedConditions.elementToBeClickable(cancelBtnLocator));
            System.out.println("✓ Found Cancel/Discard button");

            // Scroll into view and click
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", cancelBtn);
            Thread.sleep(500);

            try {
                cancelBtn.click();
                System.out.println("✓ Clicked Discard Draft button (normal click)");
            } catch (Exception e) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", cancelBtn);
                System.out.println("✓ Clicked Discard Draft button (JS click)");
            }

            Thread.sleep(1000);

            // Check if confirmation popup appears
            try {
                By confirmYesBtn = By.xpath("//button[normalize-space()='Yes' or normalize-space()='Confirm']");
                if (driver.findElements(confirmYesBtn).size() > 0) {
                    System.out.println("⚠️ Confirmation popup appeared");
                    WebElement yesBtn = explicitWait.until(ExpectedConditions.elementToBeClickable(confirmYesBtn));
                    yesBtn.click();
                    System.out.println("✓ Clicked 'Yes' to confirm discard");
                    Thread.sleep(1500);
                }
            } catch (Exception e) {
                System.out.println("No confirmation popup (or already dismissed)");
            }

            System.out.println("✓ Draft discarded successfully");

        } catch (Exception e) {
            System.out.println("❌ Error discarding draft: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Add a single transition between SPECIFIC steps and status
     * 
     * @param fromStep      Name of the source step
     * @param triggerStatus Name of the status to trigger transition
     * @param toStep        Name of the target step
     */
    public void addTransition(String fromStep, String triggerStatus, String toStep) throws InterruptedException {
        System.out.println("\n📌 Adding specific transition: " + fromStep + " -> " + toStep + " on " + triggerStatus);

        try {
            if (tryClickGlobalButton("Add Transition")) {
                System.out.println("  ✓ Clicked 'Add Transition' from Global Toolbar");
            } else {
                clickPlusButtonOption("Add Transition");
            }
        } catch (Exception e) {
            try {
                By addTransitionBtn = By.xpath("//button[contains(., 'Add Transition')]");
                WebElement transBtn = new WebDriverWait(driver, Duration.ofSeconds(5))
                        .until(ExpectedConditions.elementToBeClickable(addTransitionBtn));
                transBtn.click();
            } catch (Exception ex) {
                throw new RuntimeException("Could not find 'Add Transition' button: " + e.getMessage());
            }
        }
        Thread.sleep(1000);

        // 1. Select "From Step"
        selectOptionFromDropdown("From Step", fromStep);

        // 2. Select "Trigger Status(es)"
        selectOptionFromDropdown("Trigger Status(es)", triggerStatus);
        try {
            driver.switchTo().activeElement().sendKeys(Keys.ESCAPE);
        } catch (Exception e) {
        }
        Thread.sleep(500);

        // 3. Select "To Step"
        selectOptionFromDropdown("To Step", toStep);

        clickSaveInModal();
    }

    /**
     * Add a Merge with SPECIFIC configuration
     * 
     * @param mergeCondition Condition (e.g., "Any", "All")
     * @param stepsToMerge   List of steps to merge
     */
    /**
     * Add a Merge with SPECIFIC configuration – backward-compatible overload
     * (no Merge Rules / proceed step). Use when you only need condition + steps.
     */
    public void addMerge(String mergeCondition, java.util.List<String> stepsToMerge)
            throws InterruptedException {
        addMerge(mergeCondition, stepsToMerge, null, null);
    }

    /**
     * Add a Merge with FULL configuration including Merge Rule(s).
     *
     * After selecting Steps to Merge the UI automatically shows a "Merge Rule(s)"
     * section with one row per selected step:
     * "When 'StepName' reaches status(es)" → status dropdown
     * followed by a "Then Proceed to Step" dropdown.
     *
     * @param mergeCondition Condition label visible in UI e.g. "AND" or "OR"
     * @param stepsToMerge   Steps to merge e.g. ["Par_Step_2","Par_Step_3"]
     * @param stepStatuses   Map of stepName → status to select per rule, e.g.
     *                       {"Par_Step_2":"Done","Par_Step_3":"Done"}
     *                       Pass null to skip Merge Rules configuration.
     * @param proceedToStep  The step to proceed to after merge e.g. "Par_Step_4"
     *                       Pass null to skip "Then Proceed to Step".
     */
    public void addMerge(String mergeCondition, java.util.List<String> stepsToMerge,
            java.util.Map<String, String> stepStatuses, String proceedToStep)
            throws InterruptedException {
        System.out.println("\n📌 Adding merge: condition=" + mergeCondition
                + ", steps=" + stepsToMerge);

        // 1. Click Add Merge
        if (tryClickGlobalButton("Add Merge")) {
            System.out.println("  ✓ Clicked 'Add Merge' from Global Toolbar");
        } else {
            clickPlusButtonOption("Add Merge");
        }
        Thread.sleep(1500); // Wait for merge modal/panel to fully render

        // 2. Select Merge Condition (AND / OR)
        selectOptionFromDropdown("Merge Condition", mergeCondition);
        Thread.sleep(800);

        // 3. Select Steps to Merge (multi-select)
        selectMultipleOptionsFromDropdown("Steps to Merge", stepsToMerge);
        Thread.sleep(1200); // Wait for Merge Rule(s) section to render

        // 4. Configure Merge Rules (per-step statuses + proceed to step)
        if (stepStatuses != null && !stepStatuses.isEmpty()) {
            configureMergeRules(stepStatuses, proceedToStep);
        }

        // 5. Save
        clickSaveInModal();
    }

    /**
     * Configures the "Merge Rule(s)" section that appears automatically after
     * Steps to Merge are selected.
     *
     * DOM structure (per step):
     * label: "When 'StepName' reaches status(es)"
     * input: placeholder="Select Status(es)"
     *
     * Followed by:
     * label: "Then Proceed to Step"
     * input: placeholder="Select Step"
     *
     * @param stepStatuses  Map of stepName → status to pick in that rule's dropdown
     * @param proceedToStep Step name to select in "Then Proceed to Step" dropdown;
     *                      pass null to skip.
     */
    private void configureMergeRules(java.util.Map<String, String> stepStatuses,
            String proceedToStep) throws InterruptedException {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        JavascriptExecutor js = (JavascriptExecutor) driver;

        System.out.println("\n  ⚙️ Configuring Merge Rule(s)...");

        // Wait for the Merge Rule(s) heading to be visible
        By mergeRulesHeading = By.xpath(
                "//h6[contains(normalize-space(),'Merge Rule')]");
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(mergeRulesHeading));
            System.out.println("  ✓ Merge Rule(s) section is visible");
        } catch (Exception e) {
            System.out.println("  ⚠️ Merge Rule(s) heading not found – proceeding anyway");
        }
        Thread.sleep(500);

        // --- Per-step status dropdowns ---
        // Each rule row has a label like: When 'Par_Step_2' reaches status(es)
        // Use step name to scope the XPath to the correct input.
        for (java.util.Map.Entry<String, String> entry : stepStatuses.entrySet()) {
            String stepName = entry.getKey();
            String statusValue = entry.getValue();
            System.out.println("  Selecting status '" + statusValue
                    + "' for merge rule of step '" + stepName + "'");

            // Scope by the container whose label text contains the step name
            // The span inside the label holds the step name (wrapped in single quotes)
            By stepRuleInput = By.xpath(
                    "//div[contains(@class,'mantine-InputWrapper-root')]"
                            + "[.//*[contains(normalize-space(),\"" + stepName + "\")]]"
                            + "//input[@placeholder='Select Status(es)']");

            try {
                WebElement input = wait.until(
                        ExpectedConditions.elementToBeClickable(stepRuleInput));
                js.executeScript("arguments[0].scrollIntoView({block:'center'});", input);
                Thread.sleep(300);
                try {
                    input.click();
                } catch (Exception e) {
                    js.executeScript("arguments[0].click();", input);
                }
                Thread.sleep(900);

                selectOptionFromCurrentDropdown(statusValue);
                Thread.sleep(500);
            } catch (Exception e) {
                System.err.println("  ❌ Failed to set status for step '"
                        + stepName + "': " + e.getMessage());
                throw new RuntimeException(
                        "Could not configure merge rule status for step: " + stepName, e);
            }
        }

        // --- Then Proceed to Step ---
        if (proceedToStep != null && !proceedToStep.isEmpty()) {
            System.out.println("  Selecting 'Then Proceed to Step': '" + proceedToStep + "'");

            // label text is exactly "Then Proceed to Step"
            // input placeholder is "Select Step"
            By proceedInput = By.xpath(
                    "//div[contains(@class,'mantine-InputWrapper-root')]"
                            + "[.//label[normalize-space()='Then Proceed to Step']]//input");

            try {
                WebElement input = wait.until(
                        ExpectedConditions.elementToBeClickable(proceedInput));
                js.executeScript("arguments[0].scrollIntoView({block:'center'});", input);
                Thread.sleep(300);
                try {
                    input.click();
                } catch (Exception e) {
                    js.executeScript("arguments[0].click();", input);
                }
                Thread.sleep(900);

                selectOptionFromCurrentDropdown(proceedToStep);
                Thread.sleep(500);
            } catch (Exception e) {
                System.err.println("  ❌ Failed to set 'Then Proceed to Step': "
                        + e.getMessage());
                throw new RuntimeException(
                        "Could not set 'Then Proceed to Step' to: " + proceedToStep, e);
            }

            System.out.println("  ✓ 'Then Proceed to Step' set to: " + proceedToStep);
        }

        System.out.println("  ✓ Merge Rules configured");
    }

    /**
     * Selects an option from the CURRENTLY OPEN Mantine dropdown using a
     * programmatic getText() / textContent scan.
     * Caller is responsible for opening the dropdown before calling this method.
     */
    private void selectOptionFromCurrentDropdown(String optionValue)
            throws InterruptedException {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        JavascriptExecutor js = (JavascriptExecutor) driver;
        Actions actions = new Actions(driver);

        By anyOptionLocator = By.xpath("//div[@role='option']");
        WebElement matchedOption = null;

        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(anyOptionLocator));
            Thread.sleep(300);

            // Pass 1: getText()
            List<WebElement> allOptions = driver.findElements(anyOptionLocator);
            System.out.println("    Options in DOM: " + allOptions.size());
            for (WebElement opt : allOptions) {
                try {
                    String txt = opt.getText().trim();
                    System.out.println("      [getText] '" + txt + "'");
                    if (txt.equalsIgnoreCase(optionValue) || txt.contains(optionValue)) {
                        js.executeScript("arguments[0].scrollIntoView({block:'nearest'});", opt);
                        Thread.sleep(100);
                        matchedOption = opt;
                        System.out.println("    ✓ Matched via getText: '" + txt + "'");
                        break;
                    }
                } catch (Exception ignored) {
                }
            }

            // Pass 2: textContent (when getText returns empty)
            if (matchedOption == null) {
                System.out.println("    getText scan missed – trying textContent...");
                allOptions = driver.findElements(anyOptionLocator);
                for (WebElement opt : allOptions) {
                    try {
                        String tc = (String) js.executeScript(
                                "return arguments[0].textContent;", opt);
                        if (tc != null) {
                            tc = tc.trim();
                            if (tc.equalsIgnoreCase(optionValue) || tc.contains(optionValue)) {
                                js.executeScript(
                                        "arguments[0].scrollIntoView({block:'nearest'});", opt);
                                Thread.sleep(100);
                                matchedOption = opt;
                                System.out.println(
                                        "    ✓ Matched via textContent: '" + tc + "'");
                                break;
                            }
                        }
                    } catch (Exception ignored) {
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("    ❌ No options in DOM: " + e.getMessage());
        }

        if (matchedOption == null) {
            List<WebElement> dbg = driver.findElements(anyOptionLocator);
            System.err.println("    ❌ Option '" + optionValue + "' not found. All "
                    + dbg.size() + " options:");
            for (WebElement d : dbg) {
                try {
                    System.err.println("       getText='" + d.getText().trim() + "'");
                } catch (Exception ignored) {
                }
            }
            throw new RuntimeException(
                    "Option '" + optionValue + "' not found in current open dropdown");
        }

        // Click cascade: native → Actions → JS
        js.executeScript("arguments[0].scrollIntoView({block:'nearest'});", matchedOption);
        Thread.sleep(200);
        boolean clicked = false;
        try {
            matchedOption.click();
            clicked = true;
            System.out.println("    ✓ Selected via native click: " + optionValue);
        } catch (Exception e1) {
            System.out.println("    Native click failed → Actions...");
        }
        if (!clicked) {
            try {
                actions.moveToElement(matchedOption).click().perform();
                clicked = true;
                System.out.println("    ✓ Selected via Actions: " + optionValue);
            } catch (Exception e2) {
                System.out.println("    Actions failed → JS click...");
            }
        }
        if (!clicked) {
            js.executeScript("arguments[0].click();", matchedOption);
            System.out.println("    ✓ Selected via JS click: " + optionValue);
        }

        js.executeScript("document.activeElement.blur();");
        Thread.sleep(300);
    }

    /**
     * Select a specific single option from a Mantine Select dropdown by text value.
     * Uses the same programmatic getText()/textContent scan as the multi-select
     * method so it is immune to Mantine's aria-hidden / normalize-space quirks.
     */
    private void selectOptionFromDropdown(String labelText, String optionValue) throws InterruptedException {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        JavascriptExecutor js = (JavascriptExecutor) driver;
        Actions actions = new Actions(driver);

        // 0. Force close any existing dropdown
        try {
            js.executeScript("document.activeElement.blur();");
            driver.switchTo().activeElement().sendKeys(Keys.ESCAPE);
        } catch (Exception ignored) {
        }
        Thread.sleep(300);

        // 1. Open the dropdown with a native click (JS click doesn't fire React events)
        By inputLocator = getRobustInputLocator(labelText);
        WebElement input = wait.until(ExpectedConditions.elementToBeClickable(inputLocator));
        js.executeScript("arguments[0].scrollIntoView({block:'center'});", input);
        Thread.sleep(200);
        try {
            input.click();
        } catch (Exception e) {
            js.executeScript("arguments[0].click();", input);
        }
        Thread.sleep(1000);

        // 2. Find the option programmatically using getText() / textContent
        // (avoids XPath normalize-space and aria-hidden filter issues)
        By anyOptionLocator = By.xpath("//div[@role='option']");
        WebElement matchedOption = null;

        try {
            wait.until(ExpectedConditions.presenceOfElementLocated(anyOptionLocator));
            Thread.sleep(300);

            // Pass 1: getText()
            List<WebElement> allOptions = driver.findElements(anyOptionLocator);
            System.out.println("  [selectSingle] '" + labelText + "' – options in DOM: " + allOptions.size());
            for (WebElement opt : allOptions) {
                try {
                    String txt = opt.getText().trim();
                    System.out.println("    [getText] '" + txt + "'");
                    if (txt.equalsIgnoreCase(optionValue) || txt.contains(optionValue)) {
                        js.executeScript("arguments[0].scrollIntoView({block:'nearest'});", opt);
                        Thread.sleep(100);
                        matchedOption = opt;
                        System.out.println("  ✓ Matched via getText: '" + txt + "'");
                        break;
                    }
                } catch (Exception ignored) {
                }
            }

            // Pass 2: textContent (when getText() returns empty for hidden items)
            if (matchedOption == null) {
                System.out.println("  getText scan failed – trying textContent...");
                allOptions = driver.findElements(anyOptionLocator);
                for (WebElement opt : allOptions) {
                    try {
                        String tc = (String) js.executeScript("return arguments[0].textContent;", opt);
                        if (tc != null) {
                            tc = tc.trim();
                            System.out.println("    [textContent] '" + tc + "'");
                            if (tc.equalsIgnoreCase(optionValue) || tc.contains(optionValue)) {
                                js.executeScript("arguments[0].scrollIntoView({block:'nearest'});", opt);
                                Thread.sleep(100);
                                matchedOption = opt;
                                System.out.println("  ✓ Matched via textContent: '" + tc + "'");
                                break;
                            }
                        }
                    } catch (Exception ignored) {
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("  ❌ No options appeared for '" + labelText + "': " + e.getMessage());
        }

        if (matchedOption == null) {
            List<WebElement> dbg = driver.findElements(anyOptionLocator);
            System.err.println("  ❌ Option '" + optionValue + "' not found. All " + dbg.size() + " options:");
            for (WebElement d2 : dbg) {
                try {
                    System.err.println("     getText='" + d2.getText().trim() + "'");
                } catch (Exception ignored) {
                }
            }
            throw new RuntimeException("Option '" + optionValue + "' not found in '" + labelText + "' dropdown");
        }

        // 3. Click – 3-strategy cascade
        js.executeScript("arguments[0].scrollIntoView({block:'nearest'});", matchedOption);
        Thread.sleep(200);
        boolean clicked = false;
        try {
            matchedOption.click();
            clicked = true;
            System.out.println("  ✓ Selected '" + optionValue + "' via native click");
        } catch (Exception e1) {
            System.out.println("  Native click failed → Actions...");
        }
        if (!clicked) {
            try {
                actions.moveToElement(matchedOption).click().perform();
                clicked = true;
                System.out.println("  ✓ Selected '" + optionValue + "' via Actions");
            } catch (Exception e2) {
                System.out.println("  Actions failed → JS click...");
            }
        }
        if (!clicked) {
            js.executeScript("arguments[0].click();", matchedOption);
            System.out.println("  ✓ Selected '" + optionValue + "' via JS click");
        }

        // 4. Close dropdown
        js.executeScript("document.activeElement.blur();");
        Thread.sleep(500);
    }

    /**
     * Select multiple specific options from a multi-select Mantine dropdown by
     * text.
     * Finds options via programmatic getText()/textContent scan (NOT fragile XPath
     * aria-hidden / normalize-space filters) so it works regardless of how Mantine
     * marks virtual-list items internally.
     */
    private void selectMultipleOptionsFromDropdown(String labelText, java.util.List<String> optionValues)
            throws InterruptedException {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        JavascriptExecutor js = (JavascriptExecutor) driver;
        Actions actions = new Actions(driver);

        // 0. Force close any existing dropdown and reset focus
        try {
            js.executeScript("document.activeElement.blur();");
            driver.switchTo().activeElement().sendKeys(Keys.ESCAPE);
        } catch (Exception ignored) {
        }
        Thread.sleep(500);

        By inputLocator = getRobustInputLocator(labelText);

        // Wait for the input to be enabled (it may be disabled until prerequisites
        // are selected, e.g. "From Step" enables "Next Parallel Step(s)")
        try {
            wait.until(ExpectedConditions.elementToBeClickable(inputLocator));
            // Extra guard: wait until data-disabled attribute is gone
            wait.until(d -> {
                List<WebElement> els = d.findElements(inputLocator);
                if (els.isEmpty())
                    return false;
                String dis = els.get(0).getAttribute("data-disabled");
                return dis == null || !"true".equals(dis);
            });
        } catch (Exception e) {
            System.out.println("  ⚠️ '" + labelText + "' input not enabled within timeout – attempting anyway");
        }

        for (String value : optionValues) {
            System.out.println("  ▶ Targeting multi-select option: '" + value + "' for '" + labelText + "'");

            // Re-fetch input each iteration to avoid stale element reference
            WebElement input = wait.until(ExpectedConditions.elementToBeClickable(inputLocator));

            // A. Scroll input into view and open the dropdown with a real click
            js.executeScript("arguments[0].scrollIntoView({block: 'center'});", input);
            Thread.sleep(300);
            try {
                input.click(); // native click – Mantine needs real browser event to open
            } catch (Exception e) {
                js.executeScript("arguments[0].click();", input);
            }
            Thread.sleep(700);

            // B. Clear any leftover text in the search box
            input.sendKeys(Keys.chord(Keys.CONTROL, "a"));
            input.sendKeys(Keys.BACK_SPACE);
            Thread.sleep(200);

            // C. Type to filter the virtual list
            System.out.println("    Typing: '" + value + "'");
            input.sendKeys(value);
            Thread.sleep(1500); // give Mantine time to filter

            // D. Find option programmatically – scan ALL div[@role='option'] using
            // Java getText() / textContent so we are immune to Mantine's
            // aria-hidden variations and normalize-space() DOM quirks.
            By anyOptionLocator = By.xpath("//div[@role='option']");
            WebElement matchedOption = null;

            try {
                wait.until(ExpectedConditions.presenceOfElementLocated(anyOptionLocator));
                Thread.sleep(400); // let virtual list fully render

                // Pass 1 – getText() reflects what the user actually sees
                List<WebElement> allOptions = driver.findElements(anyOptionLocator);
                System.out.println("    Options in DOM: " + allOptions.size());
                for (WebElement opt : allOptions) {
                    try {
                        String txt = opt.getText().trim();
                        System.out.println("      [getText] '" + txt + "'");
                        if (txt.equalsIgnoreCase(value) || txt.contains(value)) {
                            js.executeScript("arguments[0].scrollIntoView({block:'nearest'});", opt);
                            Thread.sleep(150);
                            matchedOption = opt;
                            System.out.println("    ✓ Matched via getText: '" + txt + "'");
                            break;
                        }
                    } catch (Exception ignored) {
                    }
                }

                // Pass 2 – textContent attribute (when getText() returns empty)
                if (matchedOption == null) {
                    System.out.println("    getText scan failed – trying textContent...");
                    allOptions = driver.findElements(anyOptionLocator);
                    for (WebElement opt : allOptions) {
                        try {
                            String tc = (String) js.executeScript(
                                    "return arguments[0].textContent;", opt);
                            if (tc != null) {
                                tc = tc.trim();
                                System.out.println("      [textContent] '" + tc + "'");
                                if (tc.equalsIgnoreCase(value) || tc.contains(value)) {
                                    js.executeScript("arguments[0].scrollIntoView({block:'nearest'});", opt);
                                    Thread.sleep(150);
                                    matchedOption = opt;
                                    System.out.println("    ✓ Matched via textContent: '" + tc + "'");
                                    break;
                                }
                            }
                        } catch (Exception ignored) {
                        }
                    }
                }

            } catch (Exception e) {
                System.err.println("    ❌ No options appeared in DOM for: " + value);
            }

            if (matchedOption == null) {
                // Full debug dump before throwing
                List<WebElement> dbg = driver.findElements(anyOptionLocator);
                System.err.println("    ❌ Could not match '" + value + "'. All "
                        + dbg.size() + " options in DOM:");
                for (WebElement d2 : dbg) {
                    try {
                        String t1 = d2.getText().trim();
                        String t2 = (String) js.executeScript(
                                "return arguments[0].textContent;", d2);
                        System.err.println("       getText='" + t1 + "' | textContent='"
                                + (t2 != null ? t2.trim() : "null") + "'");
                    } catch (Exception ignored) {
                    }
                }
                throw new RuntimeException(
                        "Option '" + value + "' not found in '" + labelText + "' dropdown");
            }

            // E. Click – 4-strategy cascade
            js.executeScript("arguments[0].scrollIntoView({block: 'nearest'});", matchedOption);
            Thread.sleep(300);
            boolean clicked = false;

            try {
                matchedOption.click();
                clicked = true;
                System.out.println("    ✓ Selected via native click: " + value);
            } catch (Exception e1) {
                System.out.println("    Native click failed → Actions...");
            }
            if (!clicked) {
                try {
                    actions.moveToElement(matchedOption).click().perform();
                    clicked = true;
                    System.out.println("    ✓ Selected via Actions: " + value);
                } catch (Exception e2) {
                    System.out.println("    Actions failed → JS click...");
                }
            }
            if (!clicked) {
                try {
                    js.executeScript("arguments[0].click();", matchedOption);
                    clicked = true;
                    System.out.println("    ✓ Selected via JS click: " + value);
                } catch (Exception e3) {
                    System.out.println("    JS click failed → ENTER...");
                }
            }
            if (!clicked) {
                matchedOption.sendKeys(Keys.ENTER);
                System.out.println("    ✓ Selected via ENTER: " + value);
            }

            // F. Clear search text for next iteration
            Thread.sleep(600);
            try {
                WebElement freshInput = driver.findElement(inputLocator);
                freshInput.sendKeys(Keys.chord(Keys.CONTROL, "a"));
                freshInput.sendKeys(Keys.BACK_SPACE);
                Thread.sleep(300);
            } catch (Exception ignored) {
            }
        }

        // Close dropdown
        try {
            js.executeScript("document.activeElement.blur();");
            driver.switchTo().activeElement().sendKeys(Keys.ESCAPE);
        } catch (Exception ignored) {
        }
        Thread.sleep(500);
    }

    // private void selectOptionsFromDropdown(String labelText, List<String>
    // optionValues) throws InterruptedException {
    // WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    // JavascriptExecutor js = (JavascriptExecutor) driver;
    // By inputLocator = getRobustInputLocator(labelText);

    // for (String value : optionValues) {

    // // 1. Open dropdown
    // WebElement input =
    // wait.until(ExpectedConditions.elementToBeClickable(inputLocator));
    // input.click();

    // // 2. Wait for dropdown options container to appear
    // By dropdownPanel = By.xpath("//div[@role='listbox']");
    // wait.until(ExpectedConditions.visibilityOfElementLocated(dropdownPanel));

    // // 3. Locate option by exact visible text
    // By optionLocator = By.xpath(
    // "//div[@role='option' and normalize-space()='" + value + "']"
    // );

    // WebElement option;

    // try {
    // option = wait.until(ExpectedConditions.elementToBeClickable(optionLocator));
    // } catch (TimeoutException e) {
    // throw new RuntimeException("❌ Option NOT found in dropdown: " + value);
    // }

    // // 4. Scroll and click
    // ((JavascriptExecutor) driver)
    // .executeScript("arguments[0].scrollIntoView({block:'nearest'});", option);

    // option.click(); // normal click first

    // System.out.println("✓ Selected: " + value);

    // Thread.sleep(500);
    // }

    /**
     * Tries to find and click a button in the Global Toolbar (Top) by its text.
     * Returns true if successful, false otherwise.
     * Uses multiple strategies to find the button for maximum reliability.
     */
    private boolean tryClickGlobalButton(String buttonName) {
        System.out.println("  Attempting to click '" + buttonName + "' from Global Toolbar...");

        // Strategy 1: Look for buttons NOT inside react-flow nodes (most specific)
        try {
            By strategy1 = By.xpath(
                    "//button[not(ancestor::div[contains(@class,'react-flow__node')]) and " +
                            "(.//span[normalize-space()='" + buttonName + "'] or normalize-space()='" + buttonName +
                            "')]");
            List<WebElement> buttons = driver.findElements(strategy1);
            for (WebElement btn : buttons) {
                if (btn.isDisplayed()) {
                    new WebDriverWait(driver, Duration.ofSeconds(2))
                            .until(ExpectedConditions.elementToBeClickable(btn));
                    btn.click();
                    System.out.println("  ✓ Clicked '" + buttonName + "' using Strategy 1 (exclude flow nodes)");
                    return true;
                }
            }
        } catch (Exception e) {
            System.out.println("  ⚠️ Strategy 1 failed: " + e.getMessage());
        }

        // Strategy 2: Look for buttons in common toolbar containers
        try {
            By strategy2 = By.xpath(
                    "//div[contains(@class,'toolbar') or contains(@class,'header') or contains(@class,'actions')]" +
                            "//button[.//span[normalize-space()='" + buttonName + "'] or normalize-space()='"
                            + buttonName + "']");
            List<WebElement> buttons = driver.findElements(strategy2);
            for (WebElement btn : buttons) {
                if (btn.isDisplayed()) {
                    new WebDriverWait(driver, Duration.ofSeconds(2))
                            .until(ExpectedConditions.elementToBeClickable(btn));
                    btn.click();
                    System.out.println("  ✓ Clicked '" + buttonName + "' using Strategy 2 (toolbar containers)");
                    return true;
                }
            }
        } catch (Exception e) {
            System.out.println("  ⚠️ Strategy 2 failed: " + e.getMessage());
        }

        // Strategy 3: Look for any visible button with the text (broadest search)
        try {
            By strategy3 = By.xpath(
                    "//button[.//span[normalize-space()='" + buttonName + "'] or normalize-space()='" + buttonName
                            + "']");
            List<WebElement> buttons = driver.findElements(strategy3);

            // Filter for buttons that are in the upper portion of the page (likely toolbar)
            for (WebElement btn : buttons) {
                if (btn.isDisplayed()) {
                    // Check if button is in upper half of viewport
                    int yPosition = btn.getLocation().getY();
                    int viewportHeight = driver.manage().window().getSize().getHeight();

                    if (yPosition < viewportHeight / 2) {
                        new WebDriverWait(driver, Duration.ofSeconds(2))
                                .until(ExpectedConditions.elementToBeClickable(btn));
                        btn.click();
                        System.out.println("  ✓ Clicked '" + buttonName + "' using Strategy 3 (upper viewport)");
                        return true;
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("  ⚠️ Strategy 3 failed: " + e.getMessage());
        }

        System.out.println("  ⚠️ Global button '" + buttonName + "' not found after trying all strategies");
        return false;
    }

    /**
     * Retrieves all available step names from the React Flow canvas.
     * /**
     * Retrieves all available step names from the React Flow canvas.
     * Scrapes node titles (excluding 'Start' and 'End').
     */
    public List<String> getAvailableStepNames() {
        System.out.println("\n🔍 Retrieving available step names from canvas...");
        List<String> stepNames = new java.util.ArrayList<>();

        // Strategy: Find all nodes in the react-flow canvas
        // Based on previous locators, nodes contain p tags with names.
        By nodeLocator = By.xpath("//div[contains(@class, 'react-flow__node')]//p");

        try {
            List<WebElement> nodes = driver.findElements(nodeLocator);
            for (WebElement node : nodes) {
                String name = node.getText().trim();
                if (!name.isEmpty() && !name.equalsIgnoreCase("Start") && !name.equalsIgnoreCase("End")) {
                    if (!stepNames.contains(name)) {
                        stepNames.add(name);
                    }
                }
            }
            System.out.println("  ✓ Found steps: " + stepNames);
        } catch (Exception e) {
            System.out.println("  ⚠️ Error retrieving step names: " + e.getMessage());
        }

        return stepNames;
    }

    // =========================================================================
    // PUBLISH METHODS
    // =========================================================================

    /**
     * Waits up to 30 s for the global "Publish" toolbar button to become enabled,
     * then clicks it to open the publish-confirmation modal.
     *
     * The button carries {@code data-disabled="true"} / {@code disabled} while the
     * workflow is incomplete; it becomes clickable once all required fields are
     * set.
     */
    public void clickPublishButton() throws InterruptedException {
        System.out.println("\n📣 Waiting for Publish button to be enabled...");
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        JavascriptExecutor js = (JavascriptExecutor) driver;

        // Wait until a Publish button with NO disabled attribute exists
        By publishEnabled = By.xpath(
                "//button[not(@disabled) and not(@data-disabled='true')]"
                        + "[.//span[normalize-space()='Publish'] or normalize-space()='Publish']");

        WebElement publishBtn = wait.until(ExpectedConditions.elementToBeClickable(publishEnabled));
        js.executeScript("arguments[0].scrollIntoView({block:'center'});", publishBtn);
        Thread.sleep(300);

        try {
            publishBtn.click();
        } catch (Exception e) {
            js.executeScript("arguments[0].click();", publishBtn);
        }
        System.out.println("  ✓ Publish button clicked – confirmation modal should appear");
        Thread.sleep(1200); // Wait for modal to animate open
    }

    /**
     * Selects the effective date in the publish-confirmation modal using today's
     * date.
     */
    public void selectEffectiveDate() throws InterruptedException {
        selectEffectiveDate(0);
    }

    /**
     * Opens the Mantine DatePickerInput calendar in the publish modal, navigates
     * to the correct month, and clicks the target day.
     *
     * Modal DOM: button[data-dates-input='true'] opens a role="dialog" calendar.
     *
     * @param daysFromToday 0 = today, 1 = tomorrow, positive = future date
     */
    public void selectEffectiveDate(int daysFromToday) throws InterruptedException {
        LocalDate targetDate = LocalDate.now().plusDays(daysFromToday);
        System.out.println("  Selecting effective date: " + targetDate);

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        JavascriptExecutor js = (JavascriptExecutor) driver;

        // Click the DatePickerInput button to open the calendar dialog
        By datePickerBtn = By.xpath(
                "//div[contains(@class,'mantine-Modal-body')]"
                        + "//button[@data-dates-input='true' or @aria-haspopup='dialog']");

        WebElement datePicker = wait.until(ExpectedConditions.elementToBeClickable(datePickerBtn));
        js.executeScript("arguments[0].scrollIntoView({block:'center'});", datePicker);
        Thread.sleep(200);
        try {
            datePicker.click();
        } catch (Exception e) {
            js.executeScript("arguments[0].click();", datePicker);
        }
        Thread.sleep(800); // Let calendar animate open

        selectDayInCalendar(targetDate);
        Thread.sleep(500);
    }

    /**
     * Navigates the open Mantine calendar dialog to the target month/year,
     * then clicks the target day button.
     *
     * Strategy:
     * 1. Look for header text containing targetMonth + targetYear.
     * 2. If mismatched, click the "next month" arrow (up to 24 clicks).
     * 3. Click the day button: not disabled, not data-outside="true", text = day
     * number.
     * 4. Fallback: click data-today="true" button.
     */
    private void selectDayInCalendar(LocalDate targetDate) throws InterruptedException {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        JavascriptExecutor js = (JavascriptExecutor) driver;

        String targetDay = String.valueOf(targetDate.getDayOfMonth());
        String targetMonth = targetDate.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH); // e.g. "February"
        String targetYear = String.valueOf(targetDate.getYear());

        System.out.println("  Navigating calendar to: " + targetMonth + " " + targetYear);

        for (int nav = 0; nav < 24; nav++) {
            // Check whether the calendar header already shows the right month & year
            List<WebElement> headers = driver.findElements(By.xpath(
                    "//div[@role='dialog']//*[contains(normalize-space(), '" + targetMonth + "')"
                            + " and contains(normalize-space(), '" + targetYear + "')]"));
            if (!headers.isEmpty()) {
                System.out.println("  ✓ Calendar is on correct month: " + targetMonth + " " + targetYear);
                break;
            }

            // Click the "next month" navigation arrow
            By nextMonthArrow = By.xpath(
                    "//button[@data-direction='next']"
                            + " | //button[@aria-label='Next month']"
                            + " | //div[@role='dialog']//button[last()]"
                            + "      [not(@data-dates-input='true')]");
            try {
                WebElement nextBtn = wait.until(ExpectedConditions.elementToBeClickable(nextMonthArrow));
                nextBtn.click();
                Thread.sleep(350);
            } catch (Exception e) {
                System.out.println("  ⚠️ Could not navigate calendar: " + e.getMessage());
                break;
            }
        }

        // Click the correct day (exclude days from adjacent months & disabled days)
        By dayButton = By.xpath(
                "//div[@role='dialog']"
                        + "//button[not(@disabled) and not(@data-outside='true')]"
                        + "[normalize-space()='" + targetDay + "']");

        try {
            WebElement dayBtn = wait.until(ExpectedConditions.elementToBeClickable(dayButton));
            js.executeScript("arguments[0].scrollIntoView({block:'nearest'});", dayBtn);
            Thread.sleep(150);
            dayBtn.click();
            System.out.println("  ✓ Selected day: " + targetDay);
        } catch (Exception e) {
            // Fallback: today's button
            System.out.println("  ⚠️ Day button not found – falling back to today");
            By todayBtn = By.xpath("//div[@role='dialog']//button[@data-today='true']");
            WebElement today = wait.until(ExpectedConditions.elementToBeClickable(todayBtn));
            today.click();
            System.out.println("  ✓ Clicked today as fallback");
        }
    }

    /**
     * Clicks the "Publish" button inside the publish-confirmation modal.
     * This button is {@code disabled} until an effective date has been selected;
     * call {@link #selectEffectiveDate(int)} before this method.
     */
    public void confirmPublish() throws InterruptedException {
        System.out.println("  Confirming publish in modal...");
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        JavascriptExecutor js = (JavascriptExecutor) driver;

        // Modal Publish button becomes enabled after date selection
        By modalPublishBtn = By.xpath(
                "//div[contains(@class,'mantine-Modal-body')]"
                        + "//button[not(@disabled) and not(@data-disabled='true')]"
                        + "[.//span[normalize-space()='Publish']]");

        WebElement publishBtn = wait.until(ExpectedConditions.elementToBeClickable(modalPublishBtn));
        js.executeScript("arguments[0].scrollIntoView({block:'center'});", publishBtn);
        Thread.sleep(300);
        try {
            publishBtn.click();
        } catch (Exception e) {
            js.executeScript("arguments[0].click();", publishBtn);
        }
        System.out.println("  ✓ Publish confirmed in modal");
        Thread.sleep(2500); // Wait for server round-trip / success toast
    }

    /**
     * Full publish flow: waits for the toolbar Publish button → clicks it →
     * selects the effective date → confirms in the modal.
     *
     * @param daysFromToday 0 = today, positive = future date
     */
    public void publishWorkflow(int daysFromToday) throws InterruptedException {
        System.out.println("\n🚀 Publishing workflow (effective in "
                + daysFromToday + " day(s) from today)...");
        clickPublishButton();
        selectEffectiveDate(daysFromToday);
        confirmPublish();
        System.out.println("✅ Workflow published successfully");
    }

    /**
     * Publishes the workflow with today's date as the effective date.
     */
    public void publishWorkflow() throws InterruptedException {
        publishWorkflow(0);
    }

    // =========================================================================
    // ADD BRANCH METHODS
    // =========================================================================

    /**
     * Adds a Branch configuration on the workflow configuration page.
     *
     * Flow (matches DOM):
     * 1. Click "Add Branch" in the global toolbar (or + menu).
     * 2. Select the "From Step" dropdown.
     * 3. For each entry in {@code branchRules}:
     * a. Click the "Add Branch Rule" hyperlink-button (enabled once From Step is
     * set).
     * b. Select "If Status is" for the newly added rule row (last in DOM).
     * c. Select "Next Step" for the same rule row.
     * 4. Click Save.
     *
     * @param fromStep    Name of the step where branching originates (e.g.
     *                    "Par_Step_1")
     * @param branchRules Ordered map of statusCondition → nextStep.
     *                    Use {@link java.util.LinkedHashMap} to preserve insertion
     *                    order.
     *                    At least 2 entries are required by the UI.
     *                    Example: {"In Progress" → "Par_Step_2", "Done" →
     *                    "Par_Step_3"}
     */
    public void addBranch(String fromStep,
            java.util.LinkedHashMap<String, String> branchRules)
            throws InterruptedException {

        System.out.println("\n🌿 Adding Branch: fromStep=" + fromStep
                + ", rules=" + branchRules);

        // 1. Open the Add Branch panel
        if (tryClickGlobalButton("Add Branch")) {
            System.out.println("  ✓ Clicked 'Add Branch' from Global Toolbar");
        } else {
            clickPlusButtonOption("Add Branch");
        }
        Thread.sleep(1500); // Let panel render

        // 2. Select From Step
        System.out.println("  Selecting From Step: " + fromStep);
        selectOptionFromDropdown("From Step", fromStep);
        Thread.sleep(800); // UI enables Add Branch Rule after From Step is chosen

        // 3. Add each branch rule
        int ruleIndex = 0;
        for (java.util.Map.Entry<String, String> rule : branchRules.entrySet()) {
            String statusCondition = rule.getKey();
            String nextStep = rule.getValue();
            ruleIndex++;

            System.out.println("  Adding Branch Rule #" + ruleIndex
                    + ": ifStatus='" + statusCondition
                    + "' → nextStep='" + nextStep + "'");

            // a. Click "Add Branch Rule" – wait until it is enabled
            By addBranchRuleBtn = By.xpath(
                    "//button[not(@disabled) and not(@data-disabled='true')]"
                            + "[.//span[normalize-space()='Add Branch Rule']]");
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            JavascriptExecutor js = (JavascriptExecutor) driver;

            WebElement addRuleBtn = wait.until(
                    ExpectedConditions.elementToBeClickable(addBranchRuleBtn));
            js.executeScript("arguments[0].scrollIntoView({block:'center'});", addRuleBtn);
            Thread.sleep(200);
            try {
                addRuleBtn.click();
            } catch (Exception e) {
                js.executeScript("arguments[0].click();", addRuleBtn);
            }
            Thread.sleep(800); // Let new rule row render

            // b. Select "If Status is" for the LAST rule row
            // Multiple rows share the same label, so always target the last one.
            selectLastLabeledInput("If Status is", statusCondition);
            Thread.sleep(500);

            // c. Select "Next Step" for the LAST rule row
            selectLastLabeledInput("Next Step", nextStep);
            Thread.sleep(500);
        }

        // 4. Save
        clickSaveInModal();
        System.out.println("  ✓ Branch saved");
    }

    /**
     * Finds the INPUT associated with the LAST occurrence of a label matching
     * {@code labelText} in the current panel, opens its dropdown, and selects
     * {@code optionValue} using the same programmatic getText scan.
     *
     * This is needed for repeated labels (e.g. "If Status is" / "Next Step")
     * that appear once per added branch rule row.
     */
    private void selectLastLabeledInput(String labelText, String optionValue)
            throws InterruptedException {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        JavascriptExecutor js = (JavascriptExecutor) driver;

        // Target the LAST input whose preceding sibling label contains labelText
        By lastInput = By.xpath(
                "(//div[contains(@class,'mantine-InputWrapper-root')]"
                        + "[.//label[normalize-space()='" + labelText + "']]//input)[last()]");

        System.out.println("    Filling '" + labelText + "' → '" + optionValue + "'");

        WebElement input = wait.until(ExpectedConditions.elementToBeClickable(lastInput));
        js.executeScript("arguments[0].scrollIntoView({block:'center'});", input);
        Thread.sleep(200);
        try {
            input.click();
        } catch (Exception e) {
            js.executeScript("arguments[0].click();", input);
        }
        Thread.sleep(800);

        selectOptionFromCurrentDropdown(optionValue);
        Thread.sleep(300);
    }

    // =========================================================================
    // PRIVATE LOCATOR HELPERS
    // =========================================================================

    private By getRobustInputLocator(String labelText) {
        // High-precision Mantine V7 locators:
        // 1. Find the div that contains the label and use it as a scope for the input
        // 2. Fallback to finding input directly following the label
        return By.xpath(
                "//div[contains(@class, 'mantine-Input-wrapper') or contains(@class, 'mantine-InputWrapper-root')][descendant::label[normalize-space()='"
                        + labelText + "']]//input " +
                        "| //label[normalize-space()='" + labelText + "']/following::input[1]");
    }
}
