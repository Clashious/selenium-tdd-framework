package com.saucedemo.tests;

import com.saucedemo.pages.LoginPage;
import com.saucedemo.pages.ProductPage;
import com.saucedemo.testdata.TestData;
import com.saucedemo.utils.BaseTest;
import com.saucedemo.utils.ConfigReader;

import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class LoginTest extends BaseTest {

    private LoginPage   loginPage;
    private ProductPage productPage;

    @BeforeMethod
    public void setUpTest() {
        loginPage   = new LoginPage(driver);
        productPage = new ProductPage(driver);
        loginPage.openLoginPage(ConfigReader.getProperty("base.url"));
    }

    @AfterMethod
    public void tearDownTest() {
    }

    @Test(priority = 1,
          description = "TC_LOGIN_001: Valid credentials redirect to Products page")
    public void testValidLogin() {
        loginPage.login(
            TestData.VALID_USERNAME,
            TestData.VALID_PASSWORD
        );
        Assert.assertTrue(
            productPage.isProductPageDisplayed(),
            "FAIL: Products page did not load after valid login"
        );
        Assert.assertEquals(
            productPage.getPageTitle(),
            TestData.PRODUCTS_PAGE_TITLE,
            "FAIL: Products page header text is incorrect"
        );
    }

    @Test(priority = 2,
          description = "TC_LOGIN_002: Invalid username shows error message")
    public void testInvalidUsername() {
        loginPage.login(
            TestData.INVALID_USERNAME,
            TestData.VALID_PASSWORD
        );
        Assert.assertTrue(
            loginPage.isErrorDisplayed(),
            "FAIL: Error message was not displayed for invalid username"
        );
        Assert.assertEquals(
            loginPage.getErrorMessage(),
            TestData.INVALID_LOGIN_ERROR,
            "FAIL: Error message text does not match expected"
        );
    }

    @Test(priority = 3,
          description = "TC_LOGIN_003: Invalid password shows error message")
    public void testInvalidPassword() {
        loginPage.login(
            TestData.VALID_USERNAME,
            TestData.INVALID_PASSWORD
        );
        Assert.assertTrue(
            loginPage.isErrorDisplayed(),
            "FAIL: Error message was not displayed for invalid password"
        );
        Assert.assertEquals(
            loginPage.getErrorMessage(),
            TestData.INVALID_LOGIN_ERROR,
            "FAIL: Error message text does not match expected"
        );
    }

    @Test(priority = 4,
          description = "TC_LOGIN_004: Empty username field shows validation error")
    public void testEmptyUsername() {
        loginPage.enterPassword(TestData.VALID_PASSWORD);
        loginPage.clickLoginButton();
        Assert.assertTrue(
            loginPage.isErrorDisplayed(),
            "FAIL: No error shown when username is empty"
        );
        Assert.assertTrue(
            loginPage.getErrorMessage().contains("Username is required"),
            "FAIL: Expected 'Username is required' error message"
        );
    }

    @Test(priority = 5,
          description = "TC_LOGIN_005: Empty password field shows validation error")
    public void testEmptyPassword() {
        loginPage.enterUsername(TestData.VALID_USERNAME);
        loginPage.clickLoginButton();
        Assert.assertTrue(
            loginPage.isErrorDisplayed(),
            "FAIL: No error shown when password is empty"
        );
        Assert.assertTrue(
            loginPage.getErrorMessage().contains("Password is required"),
            "FAIL: Expected 'Password is required' error message"
        );
    }

    @Test(priority = 6,
          description = "TC_LOGIN_006: Locked out user sees specific error")
    public void testLockedOutUser() {
        loginPage.login(
            TestData.LOCKED_USERNAME,
            TestData.VALID_PASSWORD
        );
        Assert.assertEquals(
            loginPage.getErrorMessage(),
            TestData.LOCKED_USER_ERROR,
            "FAIL: Locked out error message does not match expected"
        );
    }

    @Test(priority = 7,
          description = "TC_LOGIN_007: Login page browser title is correct")
    public void testLoginPageTitle() {
        Assert.assertEquals(
            loginPage.getPageTitle(),
            TestData.LOGIN_PAGE_TITLE,
            "FAIL: Login page title does not match 'Swag Labs'"
        );
    }

    @Test(priority = 8,
          description = "TC_LOGIN_008: Logout redirects to login page")
    public void testLogout() {
        System.out.println("[testLogout] Starting login...");
        loginPage.login(
            TestData.VALID_USERNAME,
            TestData.VALID_PASSWORD
        );
        Assert.assertTrue(
            productPage.isProductPageDisplayed(),
            "FAIL: Could not reach products page to test logout"
        );
        System.out.println("[testLogout] On products page. Starting logout...");

        productPage.logout();

        System.out.println(
            "[testLogout] After logout URL: " + driver.getCurrentUrl()
        );
        System.out.println(
            "[testLogout] After logout title: " + driver.getTitle()
        );

        boolean loginPageShown = loginPage.isLoginPageDisplayed();
        System.out.println(
            "[testLogout] isLoginPageDisplayed returned: " + loginPageShown
        );

        Assert.assertTrue(
            loginPageShown,
            "FAIL: Login page not shown after logout. URL was: "
            + driver.getCurrentUrl()
        );
    }
}