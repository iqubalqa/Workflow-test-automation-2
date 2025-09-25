package utils;
import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import java.time.Duration;
import java.util.List;

public class WaitUtils {

    private final WebDriver driver;
    private final WebDriverWait wait;

    public WaitUtils(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(20));
    }

    public WebElement waitForVisibility(By locator) {

        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public WebElement waitForClickability(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    public WebElement waitForPresence(By locator) {
        return wait.until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    public boolean waitForInvisibility(By locator) {
        return wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    public boolean waitForText(By locator, String text) {
        return wait.until(ExpectedConditions.textToBePresentInElementLocated(locator, text));
    }

    public List<WebElement> waitForAllVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locator));
    }

    public void waitForPageLoadComplete() {
        new WebDriverWait(driver, Duration.ofSeconds(20)).until(
                webDriver -> ((JavascriptExecutor) webDriver)
                        .executeScript("return document.readyState").equals("complete"));
    }

    public void sendKeysWhenReady(By locator, String text) {
        waitForClickability(locator);
        WebElement input = driver.findElement(locator); // fresh element
        input.clear();
        input.sendKeys(text);
    }

    public void clickWhenReady(By locator) {
        waitForClickability(locator);
        driver.findElement(locator).click(); // fresh element
    }

//    public class ReportManager {
//        private static ExtentReports extent;
//        @Getter
//        private static ExtentTest test;
//
//        public static ExtentReports getInstance() {
//            if (extent == null) {
//                ExtentSparkReporter spark = new ExtentSparkReporter("reports/Extentreport.html");
//                // create config object
//                com.aventstack.extentreports.reporter.configuration.ExtentSparkReporterConfig config = spark.config();
//
//                // set properties
//                config.setDocumentTitle("Automation Report");
//                config.setReportName("Workflow Automation Test Report");
//
//
//                extent = new ExtentReports();
//                extent.attachReporter(spark);
//            }
//            return extent;
//        }
//
//        public static ExtentTest createTest(String testName) {
//            test = getInstance().createTest(testName);
//            return test;
//        }
//        public static ExtentTest getTest() {
//            if (test == null) {
//                throw new IllegalStateException("ExtentTest not initialized. Call ReportManager.createTest() first.");
//            }
//            return test;
//        }
//
//    }

    public static class ReportManager {
        private static ExtentReports extent;
        public static ExtentTest test;

        public static ExtentReports getInstance() {
            if (extent == null) {
                ExtentSparkReporter spark = new ExtentSparkReporter("reports/ExtentReport.html");
                spark.config().setDocumentTitle("Automation Report");
                spark.config().setReportName("Workflow Automation Test Report");
                extent = new ExtentReports();
                extent.attachReporter(spark);
            }
            return extent;
        }

        public static void createTest(String testName) {
            test = getInstance().createTest(testName);
        }

        public static ExtentTest getTest() {
            if (test == null) {
                test = getInstance().createTest("DefaultTest");
            }
            return test;
        }
    }


    // For single WebElement conditions
    public WebElement until(ExpectedCondition<WebElement> condition) {
        return wait.until(condition);
    }

    // For list of WebElements
    public List<WebElement> untilList(ExpectedCondition<List<WebElement>> condition) {
        return wait.until(condition);
    }
}


