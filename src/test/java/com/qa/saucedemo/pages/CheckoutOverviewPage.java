package com.qa.saucedemo.pages;

import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/** Checkout step two - order summary (/checkout-step-two.html). */
public class CheckoutOverviewPage extends BasePage {

    private final By itemPrices = By.cssSelector("[data-test='inventory-item-price']");
    private final By itemNames  = By.cssSelector("[data-test='inventory-item-name']");
    private final By subtotal   = By.cssSelector("[data-test='subtotal-label']");
    private final By tax        = By.cssSelector("[data-test='tax-label']");
    private final By total      = By.cssSelector("[data-test='total-label']");
    private final By finish     = By.cssSelector("[data-test='finish']");
    private final By cancel     = By.cssSelector("[data-test='cancel']");

    public CheckoutOverviewPage(WebDriver driver) {
        super(driver);
    }

    public boolean isLoaded() {
        return isDisplayed(finish) && currentUrl().contains("checkout-step-two");
    }

    public List<String> itemNames() {
        List<String> out = new ArrayList<>();
        for (WebElement e : driver.findElements(itemNames)) out.add(e.getText().trim());
        return out;
    }

    public double sumOfItemPrices() {
        double sum = 0;
        for (WebElement e : driver.findElements(itemPrices)) sum += money(e.getText());
        return sum;
    }

    public double subtotal() { return money(text(subtotal)); }
    public double tax()      { return money(text(tax)); }
    public double total()    { return money(text(total)); }

    /** "Item total: $29.99" -> 29.99 */
    private double money(String s) {
        return Double.parseDouble(s.substring(s.indexOf('$') + 1).trim());
    }

    public CheckoutCompletePage finish() {
        click(finish);
        return new CheckoutCompletePage(driver);
    }

    public InventoryPage cancel() {
        click(cancel);
        return new InventoryPage(driver);
    }
}
