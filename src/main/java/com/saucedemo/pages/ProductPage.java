package com.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * ProductPage - Page Object for the Products/Inventory page.
 * URL after login: https://www.saucedemo.com/inventory.html
 *
 * RESPONSIBILITY:
 *   - All locators for the product listing page
 *   - Actions: add to cart, navigate to cart, logout
 *   - Getters: page title, cart count, product names list
 */
public class ProductPage {

    // ─── WebDriver ─────────────────────────────────────────────────
    private WebDriver driver;
    private WebDriverWait wait;

    // ─── Locators ──────────────────────────────────────────────────

    // Page header title — shows "Products"
    private By pageTitle         = By.cssSelector(".title");

    // All product name elements on the page
    private By productNames      = By.cssSelector(".inventory_item_name");

    // All "Add to cart" / "Remove" buttons
    private By addToCartButtons  = By.cssSelector(".btn_inventory");

    // Shopping cart icon badge (shows item count e.g. "1", "2")
    private By cartBadge         = By.cssSelector(".shopping_cart_badge");

    // Shopping cart icon (click to go to cart page)
    private By cartIcon          = By.cssSelector(".shopping_cart_link");

    // Burger menu (top-left hamburger icon)
    private By burgerMenu        = By.id("react-burger-menu-btn");

    // Logout link (inside burger menu)
    private By logoutLink        = By.id("logout_sidebar_link");

    // Inventory container — confirms products page is loaded
    private By inventoryContainer = By.id("inventory_container");

    // ─── Constructor ───────────────────────────────────────────────
    public ProductPage(WebDriver driver) {
        this.driver = driver;
        this.wait   = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    // ─── Verifications ─────────────────────────────────────────────

    /**
     * Confirms the Products page has loaded successfully.
     * Used right after login to verify redirect was successful.
     *
     * @return true if inventory container is visible
     */
    public boolean isProductPageDisplayed() {
        try {
            return wait.until(
                ExpectedConditions.visibilityOfElementLocated(inventoryContainer)
            ).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Returns the page header text.
     * Expected: "Products"
     *
     * @return header text as String
     */
    public String getPageTitle() {
        return wait.until(
            ExpectedConditions.visibilityOfElementLocated(pageTitle)
        ).getText();
    }

    // ─── Product Actions ───────────────────────────────────────────

    /**
     * Returns a list of all product names currently shown on the page.
     * Used to verify specific products exist.
     *
     * @return List of product name strings
     */
    public List<String> getAllProductNames() {
        List<WebElement> elements = wait.until(
            ExpectedConditions.visibilityOfAllElementsLocatedBy(productNames)
        );
        List<String> names = new ArrayList<>();
        for (WebElement el : elements) {
            names.add(el.getText());
        }
        return names;
    }

    /**
     * Adds the FIRST product on the page to the cart.
     * (Sauce Labs Backpack is always first on saucedemo.com)
     */
    public void addFirstProductToCart() {
        List<WebElement> buttons = wait.until(
            ExpectedConditions.visibilityOfAllElementsLocatedBy(addToCartButtons)
        );
        buttons.get(0).click();
    }

    /**
     * Adds a product to cart by its exact product name.
     * Finds the matching product card and clicks its "Add to cart" button.
     *
     * How it works:
     *   - Each product is in a div.inventory_item
     *   - Inside that div: .inventory_item_name (text) + button.btn_inventory
     *   - We find the item whose name matches, then find the button inside it
     *
     * @param productName - exact product name e.g. "Sauce Labs Backpack"
     */
    public void addProductToCartByName(String productName) {
        // XPath: find the inventory_item that contains our product name,
        // then find the button inside it
        String xpath = "//div[@class='inventory_item'][.//div[text()='"
                       + productName
                       + "']]//button";
        WebElement addButton = wait.until(
            ExpectedConditions.elementToBeClickable(By.xpath(xpath))
        );
        addButton.click();
    }

    /**
     * Adds two specific products to the cart by name.
     * Convenience method used in multi-item cart tests.
     *
     * @param product1 - first product name
     * @param product2 - second product name
     */
    public void addTwoProductsToCart(String product1, String product2) {
        addProductToCartByName(product1);
        addProductToCartByName(product2);
    }

    // ─── Cart Navigation ───────────────────────────────────────────

    /**
     * Returns the number shown on the cart badge icon.
     * e.g. returns "1" when one item is in cart.
     * Returns "0" if badge is not visible (empty cart).
     *
     * @return cart item count as String
     */
    public String getCartBadgeCount() {
        try {
            return wait.until(
                ExpectedConditions.visibilityOfElementLocated(cartBadge)
            ).getText();
        } catch (Exception e) {
            return "0";
        }
    }

    /**
     * Checks whether the cart badge is visible.
     * Badge only appears when cart has at least 1 item.
     *
     * @return true if badge is visible
     */
    public boolean isCartBadgeVisible() {
        try {
            return driver.findElement(cartBadge).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Clicks the shopping cart icon to navigate to the Cart page.
     */
    public void clickCartIcon() {
        wait.until(
            ExpectedConditions.elementToBeClickable(cartIcon)
        ).click();
    }

    // ─── Logout ────────────────────────────────────────────────────

    /**
     * Logs out by opening burger menu then clicking Logout.
     * Two-step action: open menu first, then click logout link.
     */
    public void logout() {
        // Step 1: Open the burger menu
        wait.until(
            ExpectedConditions.elementToBeClickable(burgerMenu)
        ).click();

        // Step 2: Wait for logout link to appear, then click it
        wait.until(
            ExpectedConditions.elementToBeClickable(logoutLink)
        ).click();
    }
}