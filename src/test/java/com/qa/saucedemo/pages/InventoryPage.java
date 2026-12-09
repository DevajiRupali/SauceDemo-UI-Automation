package com.qa.saucedemo.pages;

import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/** Products page (/inventory.html). */
public class InventoryPage extends BasePage {

    private final By container = By.cssSelector("[data-test='inventory-container']");
    private final By items     = By.cssSelector("[data-test='inventory-item']");
    private final By names     = By.cssSelector("[data-test='inventory-item-name']");
    private final By prices    = By.cssSelector("[data-test='inventory-item-price']");
    private final By sort      = By.cssSelector("[data-test='product-sort-container']");
    private final By active    = By.cssSelector("[data-test='active-option']");

    public final HeaderComponent header;

    public InventoryPage(WebDriver driver) {
        super(driver);
        this.header = new HeaderComponent(driver);
    }

    public boolean isLoaded() {
        return isDisplayed(container) && currentUrl().contains("inventory");
    }

    public int productCount() {
        return allVisible(items).size();
    }

    public List<String> productNames() {
        List<String> out = new ArrayList<>();
        for (WebElement e : allVisible(names)) out.add(e.getText().trim());
        return out;
    }

    public List<Double> productPrices() {
        List<Double> out = new ArrayList<>();
        for (WebElement e : allVisible(prices)) out.add(Double.parseDouble(e.getText().replace("$", "").trim()));
        return out;
    }

    /** value: az | za | lohi | hilo */
    public void sortBy(String value) {
        selectByValue(sort, value);
    }

    public String activeSort() {
        return text(active);
    }

    /** XPath of the product card whose visible name matches. */
    private String card(String product) {
        return "//div[@data-test='inventory-item'][.//div[@data-test='inventory-item-name' and normalize-space()='"
                + product + "']]";
    }

    /** Clicks "Add to cart" / "Remove" for a product, located by its visible name. */
    public void toggleCart(String product) {
        click(By.xpath(card(product) + "//button"));
    }

    public String buttonText(String product) {
        return text(By.xpath(card(product) + "//button"));
    }

    public String priceOf(String product) {
        return text(By.xpath(card(product) + "//div[@data-test='inventory-item-price']"));
    }

    public ProductPage openProduct(String product) {
        click(By.xpath("//div[@data-test='inventory-item-name' and normalize-space()='" + product + "']"));
        return new ProductPage(driver);
    }
}
