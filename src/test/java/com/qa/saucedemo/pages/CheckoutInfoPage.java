package com.qa.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Checkout step one - customer information (/checkout-step-one.html). */
public class CheckoutInfoPage extends BasePage {

    private final By firstName  = By.cssSelector("[data-test='firstName']");
    private final By lastName   = By.cssSelector("[data-test='lastName']");
    private final By postalCode = By.cssSelector("[data-test='postalCode']");
    private final By continueBtn = By.cssSelector("[data-test='continue']");
    private final By cancel     = By.cssSelector("[data-test='cancel']");
    private final By error      = By.cssSelector("[data-test='error']");

    public CheckoutInfoPage(WebDriver driver) {
        super(driver);
    }

    public CheckoutOverviewPage fillAndContinue(String first, String last, String zip) {
        if (!first.isEmpty()) type(firstName, first);
        if (!last.isEmpty()) type(lastName, last);
        if (!zip.isEmpty()) type(postalCode, zip);
        click(continueBtn);
        return new CheckoutOverviewPage(driver);
    }

    public String errorMessage() {
        return text(error);
    }

    public CartPage cancel() {
        click(cancel);
        return new CartPage(driver);
    }
}
