package com.qa.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    private final By username = By.cssSelector("[data-test='username']");
    private final By password = By.cssSelector("[data-test='password']");
    private final By loginBtn = By.cssSelector("[data-test='login-button']");
    private final By error    = By.cssSelector("[data-test='error']");
    private final By errorX   = By.cssSelector("[data-test='error-button']");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public InventoryPage loginAs(String user, String pass) {
        type(username, user);
        type(password, pass);
        click(loginBtn);
        return new InventoryPage(driver);
    }

    public String errorMessage() {
        return text(error);
    }

    public void closeError() {
        click(errorX);
    }

    public boolean isErrorShown() {
        return isPresentNow(error);
    }

    public boolean isLoaded() {
        return isDisplayed(loginBtn);
    }
}
