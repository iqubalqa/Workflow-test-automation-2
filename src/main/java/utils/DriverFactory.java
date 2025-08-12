package utils;


import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import io.github.bonigarcia.wdm.WebDriverManager;

public class DriverFactory {

    // Thread-safe WebDriver instance (for parallel test execution)
    private static ThreadLocal<WebDriver> tlDriver = new ThreadLocal<>();

    // Start driver based on browser type
    public WebDriver initDriver(String browser) {
        System.out.println("Initializing driver for browser: " + browser);

        if (browser.equalsIgnoreCase("chrome")) {
            WebDriverManager.chromedriver().setup();
            tlDriver.set(new ChromeDriver());
        }
        // Add support for more browsers if needed
        else {
            throw new RuntimeException("Unsupported browser: " + browser);
        }

        getDriver().manage().window().maximize();
        return getDriver();
    }

    // Get the current thread's WebDriver
    public static WebDriver getDriver() {
        return tlDriver.get();
    }



    // Clean up
    public void quitDriver() {
        if (getDriver() != null) {
//            getDriver().quit();
//            tlDriver.remove();
        }
    }
}
