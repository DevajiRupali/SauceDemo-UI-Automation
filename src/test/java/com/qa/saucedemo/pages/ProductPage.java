package com.qa.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Product details page (/inventory-item.html?id=N). */
public class ProductPage extends BasePage {

    private final By name   = By.cssSelector("[data-test='inventory-item-name']");
    private final By desc   = By.cssSelector("[data-test='inventory-item-desc']");
    private final By price  = By.cssSelector("[data-test='inventory-item-price']");
    private final By button = By.cssSelector("button.btn_inventory, button[data-test^='add-to-cart'], button[data-test^='remove']");
    private final By back   = By.cssSelector("[data-test='back-to-products']");

    public ProductPage(WebDriver driver) {
        super(driver);
    }

    public String name()        { return text(name); }
    public String description() { return text(desc); }
    public String price()       { return text(price); }
    public void toggleCart()    { click(button); }
    public String buttonText()  { return text(button); }

    public InventoryPage backToProducts() {
        click(back);
        return new InventoryPage(driver);
    }
}
