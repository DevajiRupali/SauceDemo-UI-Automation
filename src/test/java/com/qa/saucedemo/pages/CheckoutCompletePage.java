package com.qa.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Order confirmation (/checkout-complete.html). */
public class CheckoutCompletePage extends BasePage {

    private final By header = By.cssSelector("[data-test='complete-header']");
    private final By backHome = By.cssSelector("[data-test='back-to-products']");

    public CheckoutCompletePage(WebDriver driver) {
        super(driver);
    }

    public String confirmation() {
        return text(header);
    }

    public InventoryPage backHome() {
        click(backHome);
        return new InventoryPage(driver);
    }
}
