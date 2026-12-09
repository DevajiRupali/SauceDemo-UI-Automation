package com.qa.saucedemo.tests;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.qa.saucedemo.base.BaseTest;
import com.qa.saucedemo.pages.InventoryPage;
import com.qa.saucedemo.pages.LoginPage;
import com.qa.saucedemo.pages.ProductPage;
import com.qa.saucedemo.utils.ConfigReader;

public class InventoryTest extends BaseTest {

    private InventoryPage inventory;

    @BeforeMethod(alwaysRun = true)
    public void login() {
        inventory = new LoginPage(driver).loginAs("standard_user", ConfigReader.get("password"));
    }

    @Test(groups = {"smoke", "sanity", "regression"}, description = "Catalogue shows 6 products with name and price")
    public void productsDisplayed() {
        Assert.assertEquals(inventory.productCount(), 6);
        Assert.assertFalse(inventory.productNames().contains(""), "A product has no name");
        Assert.assertTrue(inventory.productPrices().stream().allMatch(p -> p > 0), "A product has no price");
    }

    @Test(groups = {"sanity", "regression"}, description = "Sort by name A-Z / Z-A")
    public void sortByName() {
        inventory.sortBy("za");
        List<String> actual = inventory.productNames();
        List<String> expected = new ArrayList<>(actual);
        expected.sort(Comparator.reverseOrder());
        Assert.assertEquals(actual, expected, "Not sorted Z-A");

        inventory.sortBy("az");
        actual = inventory.productNames();
        expected = new ArrayList<>(actual);
        Collections.sort(expected);
        Assert.assertEquals(actual, expected, "Not sorted A-Z");
    }

    @DataProvider(name = "priceSorts")
    public Object[][] priceSorts() {
        return new Object[][] {{"lohi"}, {"hilo"}};
    }

    @Test(dataProvider = "priceSorts", groups = {"regression"}, description = "Sort by price low-high / high-low")
    public void sortByPrice(String order) {
        inventory.sortBy(order);
        List<Double> actual = inventory.productPrices();
        List<Double> expected = new ArrayList<>(actual);
        Collections.sort(expected);
        if (order.equals("hilo")) Collections.reverse(expected);
        Assert.assertEquals(actual, expected, "Prices not sorted " + order);
    }

    @Test(groups = {"regression"}, description = "Product detail page matches the catalogue entry")
    public void productDetailsMatchList() {
        String product = "Sauce Labs Backpack";
        String listPrice = inventory.priceOf(product);
        ProductPage page = inventory.openProduct(product);
        Assert.assertEquals(page.name(), product);
        Assert.assertEquals(page.price(), listPrice);
        Assert.assertFalse(page.description().isEmpty(), "Description missing");
        Assert.assertTrue(page.backToProducts().isLoaded());
    }

    @Test(groups = {"regression"}, description = "Reset App State clears the cart")
    public void resetAppState() {
        inventory.toggleCart("Sauce Labs Backpack");
        Assert.assertEquals(inventory.header.cartCount(), 1);
        inventory.header.resetAppState();
        driver.navigate().refresh();
        Assert.assertEquals(new InventoryPage(driver).header.cartCount(), 0, "Cart not cleared by reset");
    }
}
