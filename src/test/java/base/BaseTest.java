package base;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.*;
import utils.DriverFactory;
import utils.WaitUtils;


public class BaseTest {

        protected WebDriver driver;
        private DriverFactory driverFactory;

        protected ExtentReports extent;
        protected ExtentTest test;

    @BeforeSuite
    public void setupReport() {
        extent = WaitUtils.ReportManager.getInstance();
    }

        @BeforeMethod
        @Parameters({"browser"})
        public void setUp() {
            driverFactory = new DriverFactory();
            driver = driverFactory.initDriver("chrome");
            driver.get("https://zealous-island-08ebc9d00.2.azurestaticapps.net/dashboard");
        }

        @AfterMethod
        public void captureResult(org.testng.ITestResult result){
        if (result.getStatus() == ITestResult.FAILURE){
            WaitUtils.ReportManager.getTest().fail("Test Failed: " + result.getThrowable());
        } else if (result.getStatus() == ITestResult.SUCCESS) {
            WaitUtils.ReportManager.getTest().pass("Test Successfully Passed");
        } else if (result.getStatus() == ITestResult.SKIP) {
            WaitUtils.ReportManager.getTest().skip("Test Case is skipped");

        }

        }
        @AfterSuite
    public void tearDownReport(){
            WaitUtils.ReportManager.getInstance().flush();
        }
    }
