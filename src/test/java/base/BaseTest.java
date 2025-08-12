package base;

import org.openqa.selenium.WebDriver;
import org.testng.annotations.*;
import utils.DriverFactory;


public class BaseTest {

        protected WebDriver driver;
        DriverFactory driverFactory;

        @BeforeMethod
        public void setUp() {
            driverFactory = new DriverFactory();
            driver = driverFactory.initDriver("chrome");
            driver.get("https://zealous-island-08ebc9d00.2.azurestaticapps.net/dashboard");
        }

        @AfterMethod
        public void tearDown() {
            driverFactory.quitDriver();
        }
    }
