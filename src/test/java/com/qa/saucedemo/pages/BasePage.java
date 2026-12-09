package com.qa.saucedemo.pages;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.qa.saucedemo.reports.ExtentLogger;
import com.qa.saucedemo.utils.ConfigReader;

/** Reusable, explicitly-waited actions. Every action is logged as a step in the Extent report. */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getInt("explicitWait", 15)));
    }

    protected WebElement visible(By by) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(by));
    }

    protected List<WebElement> allVisible(By by) {
        return wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(by));
    }

    protected void click(By by) {
        ExtentLogger.step("Click " + by);
        wait.until(ExpectedConditions.elementToBeClickable(by)).click();
    }

    protected void jsClick(By by) {
        ExtentLogger.step("JS click " + by);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", visible(by));
    }

    protected void type(By by, String text) {
        ExtentLogger.step("Type into " + by + ": " + (by.toString().toLowerCase().contains("password") ? "******" : text));
        WebElement el = visible(by);
        el.clear();
        el.sendKeys(text);
    }

    protected void selectByValue(By by, String value) {
        ExtentLogger.step("Select value '" + value + "' in " + by);
        new Select(visible(by)).selectByValue(value);
    }

    protected String text(By by) {
        return visible(by).getText().trim();
    }

    protected boolean isDisplayed(By by) {
        try {
            return visible(by).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    protected boolean isPresentNow(By by) {
        return !driver.findElements(by).isEmpty();
    }

    protected void waitForUrl(String part) {
        wait.until(ExpectedConditions.urlContains(part));
    }

    public String currentUrl() {
        return driver.getCurrentUrl();
    }

    public String title() {
        return driver.getTitle();
    }
}
