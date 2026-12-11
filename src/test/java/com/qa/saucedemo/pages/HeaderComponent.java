package com.qa.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Header shared by every page after login: cart icon/badge and the burger menu. */
public class HeaderComponent extends BasePage {

    private final By cartLink   = By.cssSelector("[data-test='shopping-cart-link']");
    private final By cartBadge  = By.cssSelector("[data-test='shopping-cart-badge']");
    private final By menuButton = By.id("react-burger-menu-btn");
    private final By logout     = By.cssSelector("[data-test='logout-sidebar-link']");
    private final By resetApp   = By.cssSelector("[data-test='reset-sidebar-link']");
    private final By pageTitle  = By.cssSelector("[data-test='title']");

    public HeaderComponent(WebDriver driver) {
        super(driver);
    }

    public int cartCount() {
        return isPresentNow(cartBadge) ? Integer.parseInt(driver.findElement(cartBadge).getText()) : 0;
    }

    public CartPage openCart() {
        click(cartLink);
        return new CartPage(driver);
    }

    public String pageTitle() {
        return text(pageTitle);
    }

    public LoginPage logout() {
        click(menuButton);
        jsClick(logout);   // menu slides in; a normal click can land mid-animation
        return new LoginPage(driver);
    }

    public void resetAppState() {
        click(menuButton);
        jsClick(resetApp); // menu slides in; a normal click can land mid-animation
    }
}
