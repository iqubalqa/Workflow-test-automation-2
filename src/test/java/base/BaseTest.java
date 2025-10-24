package base;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.annotations.*;
import utils.WaitUtils;

import java.time.Duration;

public class BaseTest {
    protected WebDriver driver;
    protected WaitUtils waitUtils;
    protected ExtentReports extent;
    protected ExtentTest test;

    @BeforeClass
    public void setupClass() {
        extent = WaitUtils.ReportManager.getInstance();
    }

    @BeforeMethod
    @Parameters("testName")
    public void setup(@Optional("DefaultTest") String testName) {
        driver = new ChromeDriver();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        driver.manage().window().maximize();
        driver.get("https://zealous-island-08ebc9d00.2.azurestaticapps.net/dashboard");

        waitUtils = new WaitUtils(driver);

        WaitUtils.ReportManager.createTest(testName);
        test = WaitUtils.ReportManager.getTest();
    }
}

//    @AfterMethod
//    public void tearDown() {
//        if (driver != null) {
//            driver.quit();
//        }
//        extent.flush();
//    }
//}
