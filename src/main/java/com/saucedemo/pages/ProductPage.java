package com.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class ProductPage {

    private WebDriver driver;
    private WebDriverWait wait;
    private JavascriptExecutor js;

    private By pageTitle          = By.cssSelector(".title");
    private By productNames       = By.cssSelector(".inventory_item_name");
    private By addToCartButtons   = By.cssSelector(".btn_inventory");
    private By cartBadge          = By.cssSelector(".shopping_cart_badge");
    private By cartIcon           = By.cssSelector(".shopping_cart_link");
    private By burgerMenu         = By.id("react-burger-menu-btn");
    private By logoutLink         = By.id("logout_sidebar_link");
    private By inventoryContainer = By.id("inventory_container");

    public ProductPage(WebDriver driver) {
        this.driver = driver;
        this.wait   = new WebDriverWait(driver, Duration.ofSeconds(20));
        this.js     = (JavascriptExecutor) driver;
    }

    // ─── Helper: JavaScript click (works in headless mode) ────
    private void jsClick(WebElement element) {
        js.executeScript("arguments[0].scrollIntoView(true);", element);
        js.executeScript("arguments[0].click();", element);
    }

    // ─── Helper: Scroll to element ────────────────────────────
    private void scrollToElement(WebElement element) {
        js.executeScript(
            "arguments[0].scrollIntoView({block: 'center'});",
            element
        );
        try { Thread.sleep(300); } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    // ─── Verifications ────────────────────────────────────────

    public boolean isProductPageDisplayed() {
        try {
            return wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                    inventoryContainer)
            ).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public String getPageTitle() {
        return wait.until(
            ExpectedConditions.visibilityOfElementLocated(pageTitle)
        ).getText();
    }

    // ─── Product Actions ──────────────────────────────────────

    public List<String> getAllProductNames() {
        List<WebElement> elements = wait.until(
            ExpectedConditions.visibilityOfAllElementsLocatedBy(
                productNames)
        );
        List<String> names = new ArrayList<>();
        for (WebElement el : elements) {
            names.add(el.getText());
        }
        return names;
    }

    public void addFirstProductToCart() {
        List<WebElement> buttons = wait.until(
            ExpectedConditions.visibilityOfAllElementsLocatedBy(
                addToCartButtons)
        );
        WebElement btn = buttons.get(0);
        scrollToElement(btn);
        jsClick(btn);
        System.out.println("[ProductPage] Added first product via JS click");
    }

    public void addProductToCartByName(String productName) {
        String xpath =
            "//div[@class='inventory_item']" +
            "[.//div[text()='" + productName + "']]//button";

        WebElement addButton = wait.until(
            ExpectedConditions.presenceOfElementLocated(By.xpath(xpath))
        );
        scrollToElement(addButton);
        jsClick(addButton);

        System.out.println(
            "[ProductPage] Added to cart: " + productName
        );

        // Wait for cart badge to update
        try { Thread.sleep(500); } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public void addTwoProductsToCart(String product1, String product2) {
        addProductToCartByName(product1);
        addProductToCartByName(product2);
    }

    // ─── Cart ─────────────────────────────────────────────────

    public String getCartBadgeCount() {
        try {
            return wait.until(
                ExpectedConditions.visibilityOfElementLocated(cartBadge)
            ).getText();
        } catch (Exception e) {
            return "0";
        }
    }

    public boolean isCartBadgeVisible() {
        try {
            return driver.findElement(cartBadge).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public void clickCartIcon() {
        WebElement icon = wait.until(
            ExpectedConditions.presenceOfElementLocated(cartIcon)
        );
        scrollToElement(icon);
        jsClick(icon);

        System.out.println("[ProductPage] Cart icon clicked via JS");

        // Wait for navigation to cart page
        wait.until(ExpectedConditions.urlContains("cart"));
        System.out.println(
            "[ProductPage] Navigated to: " + driver.getCurrentUrl()
        );
    }

    // ─── Logout ───────────────────────────────────────────────

    public void logout() {
        try {
            // Scroll to top first
            js.executeScript("window.scrollTo(0, 0);");
            Thread.sleep(500);

            // Click burger menu via JS
            WebElement burger = wait.until(
                ExpectedConditions.presenceOfElementLocated(burgerMenu)
            );
            jsClick(burger);
            System.out.println("[ProductPage] Burger menu clicked");
            Thread.sleep(800);

            // Wait for logout link and click via JS
            WebElement logout = wait.until(
                ExpectedConditions.presenceOfElementLocated(logoutLink)
            );
            jsClick(logout);
            System.out.println("[ProductPage] Logout clicked");

            // Wait for login page to load
            wait.until(
                ExpectedConditions.presenceOfElementLocated(
                    By.id("login-button"))
            );
            System.out.println(
                "[ProductPage] Back on login page: "
                + driver.getCurrentUrl()
            );

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}