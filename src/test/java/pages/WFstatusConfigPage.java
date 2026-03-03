package pages;

import java.util.Random;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import utils.WaitUtils;

public class WFstatusConfigPage {

    private final WebDriver driver;
    private final WaitUtils wait;

    // Locators based on provided DOM
    private final By statusesTab = By.xpath("//p[normalize-space()='Statuses']");
    private final By createStatusButton = By.xpath("//button[.//span[normalize-space()='Create Status']]");
    private final By statusNameInput = By.xpath("//input[@placeholder='Enter Status Name']");
    private final By statusDescriptionTextarea = By.xpath("//textarea[@placeholder='Enter Status Description']");
    private final By colorCodeInput = By.xpath("//input[@placeholder='Select Color Code']");
    private final By saveButton = By.xpath("//button[.//span[normalize-space()='Save']]");

    public WFstatusConfigPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WaitUtils(driver);
    }

    public void clickCreateStatus() {
        wait.clickWhenReady(createStatusButton);
        System.out.println(" Clicked 'Create Status' button.");
    }

    public void enterStatusName(String name) {
        wait.sendKeysWhenReady(statusNameInput, name);
    }

    public void enterStatusDescription(String description) {
        wait.sendKeysWhenReady(statusDescriptionTextarea, description);
    }

    public void clickColorPicker() {
        wait.clickWhenReady(colorCodeInput);
    }

    public void pickColor(String hexCode) {
        // This might need refinement based on how the color picker works in the UI
        // For now, let's try to type if it allows, or just click the picker.
        WebElement input = wait.waitForClickability(colorCodeInput);
        input.clear();
        input.sendKeys(hexCode);
        input.sendKeys(Keys.ENTER);
    }

    public void clickSave() {
        wait.clickWhenReady(saveButton);
        System.out.println("✅ Status configuration saved.");
    }

    public void configureStatus(String name, String description, String color) throws InterruptedException {
        enterStatusName(name);
        enterStatusDescription(description);
        pickColor(color);
        Thread.sleep(500);
        clickSave();
    }

    public static String generateRandomText(String prefix, int length) {
        String letters = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        StringBuilder sb = new StringBuilder(prefix + "_");
        Random random = new Random();

        for (int i = 0; i < length; i++) {
            sb.append(letters.charAt(random.nextInt(letters.length())));
        }

        return sb.toString();
    }
}
