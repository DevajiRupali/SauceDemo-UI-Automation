package com.qa.saucedemo.tests;

import java.util.List;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import com.qa.saucedemo.base.BaseTest;
import com.qa.saucedemo.pages.CartPage;
import com.qa.saucedemo.pages.InventoryPage;
import com.qa.saucedemo.pages.LoginPage;
import com.qa.saucedemo.utils.ConfigReader;

public class CartTest extends BaseTest {

    private InventoryPage inventory;

    @BeforeMethod(alwaysRun = true)
    public void login() {
        inventory = new LoginPage(driver).loginAs("standard_user", ConfigReader.get("password"));
    }

    @Test(groups = {"smoke", "sanity", "regression"}, description = "Add one item: badge = 1, button turns to Remove")
    public void addSingleItem() {
        inventory.toggleCart("Sauce Labs Backpack");
        Assert.assertEquals(inventory.header.cartCount(), 1);
        Assert.assertEquals(inventory.buttonText("Sauce Labs Backpack"), "Remove");
    }

    @Test(groups = {"sanity", "regression"}, description = "Add several items and see them in the cart")
    public void addMultipleItems() {
        String[] items = {"Sauce Labs Backpack", "Sauce Labs Bike Light", "Sauce Labs Onesie"};
        for (String i : items) inventory.toggleCart(i);
        Assert.assertEquals(inventory.header.cartCount(), items.length);

        CartPage cart = inventory.header.openCart();
        List<String> names = cart.itemNames();
        for (String i : items) Assert.assertTrue(names.contains(i), i + " missing in cart");
        Assert.assertTrue(cart.quantities().stream().allMatch(q -> q.equals("1")), "Quantity should be 1");
    }

    @Test(groups = {"regression"}, description = "Remove from the products page updates badge and button")
    public void removeFromInventory() {
        inventory.toggleCart("Sauce Labs Backpack");
        inventory.toggleCart("Sauce Labs Backpack");
        Assert.assertEquals(inventory.header.cartCount(), 0);
        Assert.assertEquals(inventory.buttonText("Sauce Labs Backpack"), "Add to cart");
    }

    @Test(groups = {"regression"}, description = "Remove from the cart page")
    public void removeFromCart() {
        inventory.toggleCart("Sauce Labs Backpack");
        inventory.toggleCart("Sauce Labs Fleece Jacket");
        CartPage cart = inventory.header.openCart();
        cart.remove("Sauce Labs Backpack");
        Assert.assertEquals(cart.itemNames(), List.of("Sauce Labs Fleece Jacket"));
        Assert.assertEquals(cart.header.cartCount(), 1);
    }

    @Test(groups = {"regression"}, description = "Cart is kept after navigating away and back")
    public void cartPersistsAcrossPages() {
        inventory.toggleCart("Sauce Labs Bolt T-Shirt");
        CartPage cart = inventory.header.openCart();
        InventoryPage back = cart.continueShopping();
        Assert.assertTrue(back.isLoaded());
        Assert.assertEquals(back.header.openCart().itemNames(), List.of("Sauce Labs Bolt T-Shirt"));
    }

    @Test(groups = {"regression"}, description = "Empty cart shows no items")
    public void emptyCart() {
        CartPage cart = inventory.header.openCart();
        Assert.assertTrue(cart.isLoaded());
        Assert.assertTrue(cart.itemNames().isEmpty());
    }
}
