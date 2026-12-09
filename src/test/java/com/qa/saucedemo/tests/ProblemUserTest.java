package com.qa.saucedemo.tests;

import java.util.HashSet;
import java.util.List;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.qa.saucedemo.base.BaseTest;
import com.qa.saucedemo.pages.InventoryPage;
import com.qa.saucedemo.pages.LoginPage;
import com.qa.saucedemo.utils.ConfigReader;

/**
 * SauceDemo ships special users with deliberate bugs. These tests are EXPECTED to fail -
 * they show the suite catches real defects. Kept in the "knownbugs" group, outside smoke/sanity/regression.
 */
public class ProblemUserTest extends BaseTest {

    @Test(groups = {"knownbugs"}, description = "problem_user: every product image should be different")
    public void problemUserImagesAreUnique() {
        InventoryPage inv = new LoginPage(driver).loginAs("problem_user", ConfigReader.get("password"));
        List<String> srcs = driver.findElements(org.openqa.selenium.By.cssSelector(".inventory_item_img img"))
                .stream().map(e -> e.getAttribute("src")).toList();
        Assert.assertEquals(new HashSet<>(srcs).size(), srcs.size(), "Same image shown for different products");
        Assert.assertTrue(inv.isLoaded());
    }

    @Test(groups = {"knownbugs"}, description = "problem_user: sorting Z-A should reorder products")
    public void problemUserSort() {
        InventoryPage inv = new LoginPage(driver).loginAs("problem_user", ConfigReader.get("password"));
        List<String> before = inv.productNames();
        inv.sortBy("za");
        Assert.assertNotEquals(inv.productNames(), before, "Sort did nothing");
    }
}
