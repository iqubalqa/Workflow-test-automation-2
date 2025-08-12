package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import utils.WaitUtils;

import java.util.List;

public class WFConfigurationPage {

    private WebDriver driver;
    private WaitUtils wait;

    public WFConfigurationPage(WebDriver driver) {

        this.driver = driver;
        this.wait = new WaitUtils(driver);
    }

    private By PlusButton = By.xpath("//svg[contains(@class, 'tabler-icon-plus')]");
    private By StepButton = By.xpath("//span[contains(@class, 'mantine-Button-label') and text()='Add Step']");
    private By StepTitle = By.xpath("//input[contains(@class, 'mantine-Input-input') and @placeholder='Enter Title' and @data-path='name']");
    private By StepDesc = By.xpath("//textarea[contains(@class, 'mantine-Textarea-input') and @placeholder='Enter Description' and @data-path='description']");

        private  By ApprovalCondition = By.xpath("//input[contains(@class, 'mantine-Select-input') and @placeholder='Select Approval Condition' and @data-path='assignmentPolicy']");
    private By ApprovalConditionDropdown(String option) {
        By InputField = By.xpath("//input[contains(@class, 'mantine-Select-input') and @placeholder='Select Approval Condition' and @data-path='assignmentPolicy']");
        wait.clickWhenReady(InputField);

        By OptionLocator = By.xpath("//div[@role='option']//span[text()='" + option + "']");
        wait.clickWhenReady(OptionLocator);
    }
//     assignee name dropdown option selection
    public void addAssignee(String assigneeName){
        //step 1 : type into the assignee field
        WebElement assigneeInput = driver.findElement(By.xpath("//input[@placeholder='Select Assignee(s)']"));
        assigneeInput.sendKeys(assigneeName);
        // Step 2: wait for the dropdown option and click it
        WebElement dropDownOption = wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//div[@role='option']//span[text()='" + assigneeName + "']")));
        dropDownOption.click();
    }

    private By ApprovalConditionOption(String option){
        return By.xpath("//div[@role='option']//span[text()='" + option + "']");
    }
    private By approvalConditionDropdownInput() {
        return By.xpath("//input[contains(@class, 'mantine-Select-input') and @placeholder='Select Approval Condition' and @data-path='assignmentPolicy']");
    }

    private By assigneeInput = By.xpath("//input[contains(@class, 'mantine-Select-input') and @placeholder='Select Assignee(s)']");
    private By assigneeSuggestion(String name){
        return By.xpath("//p[contains(@class,'mantine-Text-root') and text()='" + name + "']");
    }
    private By saveButton = By.xpath("//span[contains(@class, 'mantine-Button-label') and text()='Save']");

    public void addStep(String Title, String Description, String Condition, List<String> assignees){
        wait.clickWhenReady(PlusButton);
        wait.clickWhenReady(StepButton);

        wait.sendKeysWhenReady(StepTitle, Title);
        wait.sendKeysWhenReady(StepDesc, Description);

       // wait.clickWhenReady(ApprovalConditionOption(Condition));
        //wait.clickWhenReady(approvalConditionDropdownInput());
        wait.clickWhenReady(approvalConditionDropdownInput());
        wait.clickWhenReady(ApprovalConditionOption(Condition));


        for (String name : assignees){
            WebElement input = wait.waitForElementToBeClickable(assigneeInput);
            input.click();
            input.clear();
            input.sendKeys(name);
            WebElement suggestion = wait.waitForElementToBeClickable(assigneeSuggestion(name));
            suggestion.click();
        }
        wait.clickWhenReady(saveButton);
    }

}
