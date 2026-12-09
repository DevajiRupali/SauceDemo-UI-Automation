package com.qa.saucedemo.tests;

import java.util.Map;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.qa.saucedemo.base.BaseTest;
import com.qa.saucedemo.pages.InventoryPage;
import com.qa.saucedemo.pages.LoginPage;
import com.qa.saucedemo.utils.ConfigReader;
import com.qa.saucedemo.utils.ExcelReader;

public class LoginTest extends BaseTest {

    @Test(groups = {"smoke", "sanity", "regression"}, description = "Standard user logs in and lands on Products")
    public void validLogin() {
        InventoryPage inventory = new LoginPage(driver).loginAs("standard_user", ConfigReader.get("password"));
        Assert.assertTrue(inventory.isLoaded(), "Inventory page not loaded");
        Assert.assertEquals(inventory.header.pageTitle(), "Products");
    }

    @DataProvider(name = "loginData")
    public Object[][] loginData() {
        return ExcelReader.provider("Login");
    }

    @Test(dataProvider = "loginData", groups = {"regression"}, description = "Login matrix from Excel: valid, locked, invalid, blank")
    public void loginMatrix(Map<String, String> d) {
        String pass = d.get("Password").equals("<config>") ? ConfigReader.get("password") : d.get("Password");
        LoginPage login = new LoginPage(driver);
        login.loginAs(d.get("Username"), pass);

        if (d.get("Expected").equalsIgnoreCase("success")) {
            Assert.assertTrue(new InventoryPage(driver).isLoaded(), d.get("TestCase") + ": should log in");
        } else {
            Assert.assertTrue(login.errorMessage().contains(d.get("Expected")),
                    d.get("TestCase") + ": expected error containing '" + d.get("Expected") + "' but got '" + login.errorMessage() + "'");
        }
    }

    @Test(groups = {"regression"}, description = "Error banner can be dismissed")
    public void dismissError() {
        LoginPage login = new LoginPage(driver);
        login.loginAs("", "");
        Assert.assertTrue(login.isErrorShown());
        login.closeError();
        Assert.assertFalse(login.isErrorShown(), "Error still visible after closing");
    }

    @Test(groups = {"smoke", "sanity", "regression"}, description = "Logout returns to login and blocks direct access")
    public void logoutAndDirectAccess() {
        InventoryPage inventory = new LoginPage(driver).loginAs("standard_user", ConfigReader.get("password"));
        LoginPage login = inventory.header.logout();
        Assert.assertTrue(login.isLoaded(), "Login page not shown after logout");

        driver.get(ConfigReader.get("baseUrl") + "inventory.html");
        Assert.assertTrue(login.errorMessage().contains("You can only access '/inventory.html' when you are logged in"),
                "Protected page opened without login");
    }

    @Test(groups = {"regression"}, description = "Performance-glitch user still logs in within the page-load limit")
    public void performanceGlitchUser() {
        long start = System.currentTimeMillis();
        InventoryPage inventory = new LoginPage(driver).loginAs("performance_glitch_user", ConfigReader.get("password"));
        Assert.assertTrue(inventory.isLoaded());
        long ms = System.currentTimeMillis() - start;
        Assert.assertTrue(ms < 15000, "Login took " + ms + " ms");
    }
}
