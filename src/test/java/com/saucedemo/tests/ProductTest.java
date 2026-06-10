package com.saucedemo.tests;

import com.saucedemo.pages.CartPage;
import com.saucedemo.pages.LoginPage;
import com.saucedemo.pages.ProductPage;
import com.saucedemo.testdata.TestData;
import com.saucedemo.utils.BaseTest;
import com.saucedemo.utils.ConfigReader;

import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * ProductTest - TDD test class for SauceDemo product & cart functionality.
 *
 * TEST SCENARIOS COVERED:
 *   ✅ TC_PROD_001 - Products page displays correct title
 *   ✅ TC_PROD_002 - Products page shows at least one product
 *   ✅ TC_PROD_003 - Specific products exist in the catalogue
 *   ✅ TC_PROD_004 - Adding one item updates cart badge to "1"
 *   ✅ TC_PROD_005 - Adding two items updates cart badge to "2"
 *   ✅ TC_PROD_006 - Cart page shows correct title after navigation
 *   ✅ TC_PROD_007 - Added product appears in cart by name
 *   ✅ TC_PROD_008 - Two added products both appear in cart
 *   ✅ TC_PROD_009 - Cart item count matches products added
 */
public class ProductTest extends BaseTest {

    // Page objects
    private LoginPage   loginPage;
    private ProductPage productPage;
    private CartPage    cartPage;

    // ─── SETUP ─────────────────────────────────────────────────────

    /**
     * @BeforeMethod - runs before EACH @Test method.
     *
     * For product tests, we ALWAYS need to be logged in first.
     * This setup:
     *   1. Opens browser (via BaseTest)
     *   2. Creates page objects
     *   3. Logs in automatically
     *   4. Verifies we're on Products page before test runs
     */
    @BeforeMethod
    public void setUpTest() {
        // Initialize page objects with shared driver from BaseTest
        loginPage   = new LoginPage(driver);
        productPage = new ProductPage(driver);
        cartPage    = new CartPage(driver);

        // Navigate to login page
        loginPage.openLoginPage(ConfigReader.getProperty("base.url"));

        // Log in with valid credentials
        // All product tests start from the Products page
        loginPage.login(
            TestData.VALID_USERNAME,
            TestData.VALID_PASSWORD
        );

        // Sanity check — confirm we're on products page
        // If this fails, the test fails immediately with clear message
        Assert.assertTrue(
            productPage.isProductPageDisplayed(),
            "SETUP FAILED: Could not reach Products page. Login may have failed."
        );
    }

    // ─── TEARDOWN ──────────────────────────────────────────────────

    @AfterMethod
    public void tearDownTest() {
        // BaseTest.tearDown() handles driver.quit()
    }

    // ─── TEST CASES ────────────────────────────────────────────────

    /**
     * TC_PROD_001 - Products Page Title
     *
     * SCENARIO: After login, verify the page header shows "Products"
     * EXPECTED: getPageTitle() returns "Products"
     */
    @Test(priority = 1,
          description = "TC_PROD_001: Products page header shows correct title")
    public void testProductsPageTitle() {
        // ASSERT — page header text
        Assert.assertEquals(
            productPage.getPageTitle(),
            TestData.PRODUCTS_PAGE_TITLE,
            "FAIL: Products page title does not show 'Products'"
        );
    }

    /**
     * TC_PROD_002 - Products Are Listed
     *
     * SCENARIO: Products page should display at least one product
     * EXPECTED: Product list is not empty
     */
    @Test(priority = 2,
          description = "TC_PROD_002: Products page lists at least one product")
    public void testProductsAreDisplayed() {
        // ACT — get all product names on page
        int productCount = productPage.getAllProductNames().size();

        // ASSERT — at least one product exists
        Assert.assertTrue(
            productCount > 0,
            "FAIL: No products found on Products page. Count: " + productCount
        );
    }

    /**
     * TC_PROD_003 - Specific Products Exist
     *
     * SCENARIO: Verify known SauceDemo products appear in the catalogue
     * EXPECTED: "Sauce Labs Backpack" and "Sauce Labs Bike Light" are listed
     */
    @Test(priority = 3,
          description = "TC_PROD_003: Specific products exist in the catalogue")
    public void testSpecificProductsExist() {
        // ACT
        java.util.List<String> products = productPage.getAllProductNames();

        // ASSERT — Backpack is in the list
        Assert.assertTrue(
            products.contains(TestData.PRODUCT_1),
            "FAIL: '" + TestData.PRODUCT_1 + "' not found in product list"
        );

        // ASSERT — Bike Light is in the list
        Assert.assertTrue(
            products.contains(TestData.PRODUCT_2),
            "FAIL: '" + TestData.PRODUCT_2 + "' not found in product list"
        );
    }

    /**
     * TC_PROD_004 - Add One Item Updates Cart Badge
     *
     * SCENARIO: Click "Add to cart" for one product
     * EXPECTED: Cart badge appears showing "1"
     */
    @Test(priority = 4,
          description = "TC_PROD_004: Adding one product shows badge count of 1")
    public void testAddOneItemToCart() {
        // ACT — add first product
        productPage.addFirstProductToCart();

        // ASSERT 1 — cart badge is now visible
        Assert.assertTrue(
            productPage.isCartBadgeVisible(),
            "FAIL: Cart badge not visible after adding one item"
        );

        // ASSERT 2 — badge shows "1"
        Assert.assertEquals(
            productPage.getCartBadgeCount(),
            TestData.CART_BADGE_ONE,
            "FAIL: Cart badge should show '1' after adding one item"
        );
    }

    /**
     * TC_PROD_005 - Add Two Items Updates Cart Badge
     *
     * SCENARIO: Click "Add to cart" for two different products
     * EXPECTED: Cart badge shows "2"
     */
    @Test(priority = 5,
          description = "TC_PROD_005: Adding two products shows badge count of 2")
    public void testAddTwoItemsToCart() {
        // ACT — add two products by name
        productPage.addTwoProductsToCart(
            TestData.PRODUCT_1,
            TestData.PRODUCT_2
        );

        // ASSERT — badge shows "2"
        Assert.assertEquals(
            productPage.getCartBadgeCount(),
            TestData.CART_BADGE_TWO,
            "FAIL: Cart badge should show '2' after adding two items"
        );
    }

    /**
     * TC_PROD_006 - Cart Page Title After Navigation
     *
     * SCENARIO: After adding item, click cart icon
     * EXPECTED: Cart page loads with title "Your Cart"
     */
    @Test(priority = 6,
          description = "TC_PROD_006: Cart page title is correct after navigation")
    public void testCartPageTitle() {
        // ARRANGE — add an item first
        productPage.addFirstProductToCart();

        // ACT — navigate to cart
        productPage.clickCartIcon();

        // ASSERT — cart page title
        Assert.assertEquals(
            cartPage.getPageTitle(),
            TestData.CART_PAGE_TITLE,
            "FAIL: Cart page title does not show 'Your Cart'"
        );
    }

    /**
     * TC_PROD_007 - Added Product Appears in Cart
     *
     * SCENARIO: Add "Sauce Labs Backpack", navigate to cart
     * EXPECTED: Backpack appears in the cart items list
     */
    @Test(priority = 7,
          description = "TC_PROD_007: Added product appears in cart by name")
    public void testAddedProductAppearsInCart() {
        // ARRANGE — add specific product
        productPage.addProductToCartByName(TestData.PRODUCT_1);

        // ACT — go to cart
        productPage.clickCartIcon();

        // ASSERT — product is in cart
        Assert.assertTrue(
            cartPage.isProductInCart(TestData.PRODUCT_1),
            "FAIL: '" + TestData.PRODUCT_1 + "' was not found in the cart"
        );
    }

    /**
     * TC_PROD_008 - Two Added Products Both Appear in Cart
     *
     * SCENARIO: Add two products, navigate to cart
     * EXPECTED: Both products are listed in cart
     */
    @Test(priority = 8,
          description = "TC_PROD_008: Both added products appear in cart")
    public void testTwoProductsAppearInCart() {
        // ARRANGE — add two products
        productPage.addTwoProductsToCart(
            TestData.PRODUCT_1,
            TestData.PRODUCT_2
        );

        // ACT — navigate to cart
        productPage.clickCartIcon();

        // ASSERT — both products are in cart
        Assert.assertTrue(
            cartPage.isProductInCart(TestData.PRODUCT_1),
            "FAIL: '" + TestData.PRODUCT_1 + "' not found in cart"
        );

        Assert.assertTrue(
            cartPage.isProductInCart(TestData.PRODUCT_2),
            "FAIL: '" + TestData.PRODUCT_2 + "' not found in cart"
        );
    }

    /**
     * TC_PROD_009 - Cart Item Count Matches Products Added
     *
     * SCENARIO: Add two products, navigate to cart
     * EXPECTED: Cart shows exactly 2 items
     */
    @Test(priority = 9,
          description = "TC_PROD_009: Cart item count matches number of products added")
    public void testCartItemCount() {
        // ARRANGE — add two products
        productPage.addTwoProductsToCart(
            TestData.PRODUCT_1,
            TestData.PRODUCT_2
        );

        // ACT — navigate to cart
        productPage.clickCartIcon();

        // ASSERT — exactly 2 items in cart
        Assert.assertEquals(
            cartPage.getCartItemCount(),
            2,
            "FAIL: Expected 2 items in cart but found: "
            + cartPage.getCartItemCount()
        );
    }
}