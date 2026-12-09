package com.qa.saucedemo.driver;

import java.time.Duration;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

import com.qa.saucedemo.utils.ConfigReader;

/** One WebDriver per thread (ThreadLocal) so suites can run in parallel. Selenium Manager downloads drivers. */
public final class DriverFactory {

    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private DriverFactory() {}

    public static WebDriver init(String browserOverride) {
        String browser = (browserOverride == null || browserOverride.isBlank())
                ? ConfigReader.get("browser", "chrome") : browserOverride;
        boolean headless = ConfigReader.getBool("headless");

        WebDriver driver;
        switch (browser.toLowerCase()) {
            case "firefox": {
                FirefoxOptions o = new FirefoxOptions();
                if (headless) o.addArguments("-headless");
                driver = new FirefoxDriver(o);
                break;
            }
            case "edge": {
                EdgeOptions o = new EdgeOptions();
                if (headless) o.addArguments("--headless=new");
                driver = new EdgeDriver(o);
                break;
            }
            default: {
                ChromeOptions o = new ChromeOptions();
                if (headless) o.addArguments("--headless=new");
                o.addArguments("--window-size=1920,1080", "--disable-notifications", "--disable-search-engine-choice-screen");
                driver = new ChromeDriver(o);
            }
        }
        // maximize() shrinks a headless window (CI) - keep the 1920x1080 set above there
        if (!headless) {
            driver.manage().window().maximize();
        } else {
            driver.manage().window().setSize(new org.openqa.selenium.Dimension(1920, 1080));
        }
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(ConfigReader.getInt("pageLoadTimeout", 60)));
        DRIVER.set(driver);
        return driver;
    }

    public static WebDriver get() {
        return DRIVER.get();
    }

    public static void quit() {
        if (DRIVER.get() != null) {
            DRIVER.get().quit();
            DRIVER.remove();
        }
    }
}
