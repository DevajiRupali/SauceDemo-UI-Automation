package com.qa.saucedemo.tests;

import java.util.Map;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.qa.saucedemo.base.BaseTest;
import com.qa.saucedemo.pages.CheckoutCompletePage;
import com.qa.saucedemo.pages.CheckoutInfoPage;
import com.qa.saucedemo.pages.CheckoutOverviewPage;
import com.qa.saucedemo.pages.InventoryPage;
import com.qa.saucedemo.pages.LoginPage;
import com.qa.saucedemo.utils.ConfigReader;
import com.qa.saucedemo.utils.ExcelReader;

public class CheckoutTest extends BaseTest {

    private InventoryPage inventory;

    @BeforeMethod(alwaysRun = true)
    public void login() {
        inventory = new LoginPage(driver).loginAs("standard_user", ConfigReader.get("password"));
    }

    @Test(groups = {"smoke", "sanity", "regression"}, description = "End-to-end purchase of one item")
    public void endToEndPurchase() {
        inventory.toggleCart("Sauce Labs Backpack");
        CheckoutOverviewPage overview = inventory.header.openCart().checkout()
                .fillAndContinue("Test", "User", "411001");
        Assert.assertTrue(overview.isLoaded(), "Overview page not shown");

        CheckoutCompletePage done = overview.finish();
        Assert.assertEquals(done.confirmation(), "Thank you for your order!");
        Assert.assertEquals(done.backHome().header.cartCount(), 0, "Cart not emptied after order");
    }

    @Test(groups = {"sanity", "regression"}, description = "Item total = sum of prices, and total = item total + tax")
    public void priceCalculation() {
        for (String i : new String[] {"Sauce Labs Backpack", "Sauce Labs Bike Light", "Sauce Labs Fleece Jacket"}) {
            inventory.toggleCart(i);
        }
        CheckoutOverviewPage o = inventory.header.openCart().checkout().fillAndContinue("Test", "User", "411001");

        Assert.assertEquals(o.subtotal(), o.sumOfItemPrices(), 0.001, "Item total != sum of prices");
        Assert.assertEquals(o.total(), o.subtotal() + o.tax(), 0.001, "Total != item total + tax");
        Assert.assertEquals(o.tax(), Math.round(o.subtotal() * 0.08 * 100) / 100.0, 0.01, "Tax is not 8%");
    }

    @DataProvider(name = "checkoutValidation")
    public Object[][] checkoutValidation() {
        return ExcelReader.provider("CheckoutValidation");
    }

    @Test(dataProvider = "checkoutValidation", groups = {"regression"}, description = "Required fields on checkout (Excel)")
    public void checkoutFieldValidation(Map<String, String> d) {
        inventory.toggleCart("Sauce Labs Onesie");
        CheckoutInfoPage info = inventory.header.openCart().checkout();
        info.fillAndContinue(d.get("FirstName"), d.get("LastName"), d.get("PostalCode"));
        Assert.assertEquals(info.errorMessage(), d.get("ExpectedError"), d.get("TestCase"));
    }

    @Test(groups = {"regression"}, description = "Cancel on overview returns to products and keeps the cart")
    public void cancelCheckout() {
        inventory.toggleCart("Sauce Labs Onesie");
        InventoryPage back = inventory.header.openCart().checkout().fillAndContinue("Test", "User", "411001").cancel();
        Assert.assertTrue(back.isLoaded());
        Assert.assertEquals(back.header.cartCount(), 1);
    }
}
