package com.saucedemo.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * LoginPage - Page Object for https://www.saucedemo.com (login screen)
 *
 * RESPONSIBILITY:
 *   - Holds all locators for the login page
 *   - Provides action methods that tests can call
 *   - Tests never call driver.findElement() directly
 *
 * TDD ROLE:
 *   - Tests in LoginTest.java will call these methods
 *   - We write this AFTER writing the failing tests (true TDD)
 *   - Right now we write it so you understand what tests will use
 */
public class LoginPage {

    // ─── WebDriver Instance ────────────────────────────────────────
    // Passed in via constructor — this page does not create its own driver
    private WebDriver driver;
    private WebDriverWait wait;

    // ─── Locators ──────────────────────────────────────────────────
    // Using By objects as constants — easy to update if locators change

    // Login form fields
    private By usernameField    = By.id("user-name");
    private By passwordField    = By.id("password");
    private By loginButton      = By.id("login-button");

    // Error handling
    private By errorMessage     = By.cssSelector("[data-test='error']");
    private By errorCloseButton = By.cssSelector(".error-button");

    // Logo — used to verify we are on the login page
    private By loginLogo        = By.cssSelector(".login_logo");

    // ─── Constructor ───────────────────────────────────────────────
    /**
     * Constructor receives the driver from BaseTest.
     * WebDriverWait is initialized here with 15 second timeout.
     *
     * @param driver - the active WebDriver session
     */
    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait   = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    // ─── Navigation ────────────────────────────────────────────────

    /**
     * Opens the SauceDemo login page.
     * Tests call this at the start of every login-related test.
     */
    public void openLoginPage(String url) {
        driver.get(url);
    }

    // ─── Actions ───────────────────────────────────────────────────

    /**
     * Types the username into the username input field.
     * Waits for element to be visible before typing.
     *
     * @param username - the username string to enter
     */
    public void enterUsername(String username) {
        WebElement field = wait.until(
            ExpectedConditions.visibilityOfElementLocated(usernameField)
        );
        field.clear();
        field.sendKeys(username);
    }

    /**
     * Types the password into the password input field.
     *
     * @param password - the password string to enter
     */
    public void enterPassword(String password) {
        WebElement field = wait.until(
            ExpectedConditions.visibilityOfElementLocated(passwordField)
        );
        field.clear();
        field.sendKeys(password);
    }

    /**
     * Clicks the Login button.
     * After this, either ProductPage loads or an error appears.
     */
    public void clickLoginButton() {
        wait.until(
            ExpectedConditions.elementToBeClickable(loginButton)
        ).click();
    }

   //
    // ONE-STEP login method.
    // Combines enterUsername + enterPassword + clickLoginButton.
    // Most tests will use this instead of calling 3 methods separately.
    //
     // @param username - username to enter
    //
    public void login(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickLoginButton();
    }

    /**
     * Closes the red error message popup by clicking the X button.
     */
    public void closeErrorMessage() {
        wait.until(
            ExpectedConditions.elementToBeClickable(errorCloseButton)
        ).click();
    }

    // ─── Getters (used in assertions inside tests) ─────────────────

    /**
     * Returns the text of the error message displayed after
     * a failed login attempt.
     * Tests use this to assert the correct error is shown.
     *
     * @return error message text as String
     */
    public String getErrorMessage() {
        return wait.until(
            ExpectedConditions.visibilityOfElementLocated(errorMessage)
        ).getText();
    }

    /**
     * Returns the current page title shown in the browser tab.
     * Used to assert we are on the right page.
     *
     * @return browser title as String
     */
    public String getPageTitle() {
        return driver.getTitle();
    }

    /**
     * Checks if the login logo is visible on the page.
     * Used to verify we are on the login page.
     *
     * @return true if logo is displayed, false otherwise
     */
    public boolean isLoginPageDisplayed() {
        try {
            System.out.println(
                "[LoginPage] Checking URL: " + driver.getCurrentUrl()
            );
            WebElement loginBtn = wait.until(
                ExpectedConditions.presenceOfElementLocated(
                    By.id("login-button"))
            );
            boolean visible = loginBtn.isDisplayed();
            System.out.println(
                "[LoginPage] login-button visible: " + visible
            );
            return visible;
        } catch (Exception e) {
            System.out.println(
                "[LoginPage] Check failed: " + e.getMessage()
            );
            return false;
        }
    }

    /**
     * Checks if the error message element is currently visible.
     * Used in negative test assertions.
     *
     * @return true if error is displayed
     */
    public boolean isErrorDisplayed() {
        try {
            return driver.findElement(errorMessage).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
}