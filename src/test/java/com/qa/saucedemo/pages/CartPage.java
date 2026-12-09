package com.qa.saucedemo.pages;

import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/** Cart page (/cart.html). */
public class CartPage extends BasePage {

    private final By cartList  = By.cssSelector("[data-test='cart-list']");
    private final By itemNames = By.cssSelector("[data-test='cart-list'] [data-test='inventory-item-name']");
    private final By quantity  = By.cssSelector("[data-test='item-quantity']");
    private final By checkout  = By.cssSelector("[data-test='checkout']");
    private final By continueShopping = By.cssSelector("[data-test='continue-shopping']");

    public final HeaderComponent header;

    public CartPage(WebDriver driver) {
        super(driver);
        this.header = new HeaderComponent(driver);
    }

    public boolean isLoaded() {
        return isDisplayed(cartList) && currentUrl().contains("cart");
    }

    public List<String> itemNames() {
        List<String> out = new ArrayList<>();
        for (WebElement e : driver.findElements(itemNames)) out.add(e.getText().trim());
        return out;
    }

    public List<String> quantities() {
        List<String> out = new ArrayList<>();
        for (WebElement e : driver.findElements(quantity)) out.add(e.getText().trim());
        return out;
    }

    public void remove(String product) {
        click(By.xpath("//div[@data-test='inventory-item'][.//div[@data-test='inventory-item-name' and normalize-space()='"
                + product + "']]//button"));
    }

    public CheckoutInfoPage checkout() {
        click(checkout);
        return new CheckoutInfoPage(driver);
    }

    public InventoryPage continueShopping() {
        click(continueShopping);
        return new InventoryPage(driver);
    }
}
