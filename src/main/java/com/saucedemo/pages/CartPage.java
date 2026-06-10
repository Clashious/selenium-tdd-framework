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
 * CartPage - Page Object for the Cart page.
 * URL: https://www.saucedemo.com/cart.html
 *
 * RESPONSIBILITY:
 *   - Locators for cart page elements
 *   - Actions: remove item, proceed to checkout, continue shopping
 *   - Getters: item names in cart, cart item count
 */
public class CartPage {

    // ─── WebDriver ─────────────────────────────────────────────────
    private WebDriver driver;
    private WebDriverWait wait;

    // ─── Locators ──────────────────────────────────────────────────

    // Page title — shows "Your Cart"
    private By pageTitle          = By.cssSelector(".title");

    // All cart item containers
    private By cartItems          = By.cssSelector(".cart_item");

    // Names of items in the cart
    private By cartItemNames      = By.cssSelector(".inventory_item_name");

    // Remove buttons (one per item)
    private By removeButtons      = By.cssSelector(".cart_button");

    // Checkout button
    private By checkoutButton     = By.id("checkout");

    // Continue Shopping button
    private By continueShoppingBtn = By.id("continue-shopping");

    // ─── Constructor ───────────────────────────────────────────────
    public CartPage(WebDriver driver) {
        this.driver = driver;
        this.wait   = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    // ─── Verifications ─────────────────────────────────────────────

    /**
     * Returns the cart page header text.
     * Expected value: "Your Cart"
     *
     * @return page title text
     */
    public String getPageTitle() {
        return wait.until(
            ExpectedConditions.visibilityOfElementLocated(pageTitle)
        ).getText();
    }

    /**
     * Returns names of all items currently in the cart.
     * Used to verify correct products were added.
     *
     * @return List of item name strings
     */
    public List<String> getCartItemNames() {
        List<WebElement> elements = wait.until(
            ExpectedConditions.visibilityOfAllElementsLocatedBy(cartItemNames)
        );
        List<String> names = new ArrayList<>();
        for (WebElement el : elements) {
            names.add(el.getText());
        }
        return names;
    }

    /**
     * Returns the number of items currently in the cart.
     *
     * @return count of cart items as int
     */
    public int getCartItemCount() {
        try {
            return driver.findElements(cartItems).size();
        } catch (Exception e) {
            return 0;
        }
    }

    /**
     * Checks whether a specific product is in the cart by name.
     *
     * @param productName - exact product name to look for
     * @return true if product is found in cart
     */
    public boolean isProductInCart(String productName) {
        List<String> names = getCartItemNames();
        return names.contains(productName);
    }

    // ─── Actions ───────────────────────────────────────────────────

    /**
     * Clicks the Checkout button to proceed to checkout.
     */
    public void clickCheckout() {
        wait.until(
            ExpectedConditions.elementToBeClickable(checkoutButton)
        ).click();
    }

    /**
     * Clicks Continue Shopping to go back to products page.
     */
    public void clickContinueShopping() {
        wait.until(
            ExpectedConditions.elementToBeClickable(continueShoppingBtn)
        ).click();
    }

    /**
     * Removes the first item from the cart.
     */
    public void removeFirstItem() {
        List<WebElement> buttons = wait.until(
            ExpectedConditions.visibilityOfAllElementsLocatedBy(removeButtons)
        );
        buttons.get(0).click();
    }
}