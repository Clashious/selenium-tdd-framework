package com.saucedemo.utils;

import io.github.bonigarcia.wdm.WebDriverManager;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.support.ui.WebDriverWait;

import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.time.Duration;

/**
 * BaseTest - Parent class for all test classes.
 *
 * LOCATION: src/test/java (NOT src/main/java)
 * REASON: TestNG scope=test means annotations only available
 *         in test sources. BaseTest uses @BeforeMethod/@AfterMethod
 *         so it MUST live in src/test/java.
 */
public class BaseTest {

    protected WebDriver driver;
    protected WebDriverWait wait;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        String browser = ConfigReader.getPropertyOrDefault("browser", "chrome");

        System.out.println(
            "\n[BaseTest] ══════════════════════════════════"
        );
        System.out.println("[BaseTest] Setting up browser: " + browser);

        driver = createDriver(browser);
        applyTimeouts();

        int explicitWait = ConfigReader.getIntProperty("explicit.wait");
        wait = new WebDriverWait(driver, Duration.ofSeconds(explicitWait));

        System.out.println("[BaseTest] Browser started successfully ✅");
        System.out.println(
            "[BaseTest] ══════════════════════════════════\n"
        );
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            System.out.println("[BaseTest] Closing browser...");
            driver.quit();
            driver = null;
            System.out.println("[BaseTest] Browser closed ✅");
        }
    }

    private WebDriver createDriver(String browser) {
        switch (browser.toLowerCase().trim()) {

        case "chrome":
            WebDriverManager.chromedriver().setup();
            ChromeOptions chromeOptions = new ChromeOptions();

            // ─── Window ────────────────────────────────────────
            chromeOptions.addArguments("--start-maximized");
            chromeOptions.addArguments("--no-sandbox");
            chromeOptions.addArguments("--disable-dev-shm-usage");
            chromeOptions.addArguments("--remote-allow-origins=*");

            // ─── Disable ALL Chrome popups ─────────────────────
            chromeOptions.addArguments("--disable-notifications");
            chromeOptions.addArguments("--disable-popup-blocking");
            chromeOptions.addArguments("--disable-save-password-bubble");
            chromeOptions.addArguments("--disable-translate");
            chromeOptions.addArguments("--disable-extensions");

            // ─── THIS IS THE KEY FIX ───────────────────────────
            // Disable password manager and credential saving completely
            java.util.Map<String, Object> prefs = new java.util.HashMap<>();
            prefs.put("credentials_enable_service", false);
            prefs.put("profile.password_manager_enabled", false);
            prefs.put("profile.password_manager_leak_detection", false);
            chromeOptions.setExperimentalOption("prefs", prefs);

            // Use a fresh Chrome profile (no saved passwords/popups)
            chromeOptions.addArguments("--incognito");

            return new ChromeDriver(chromeOptions);

            case "firefox":
                WebDriverManager.firefoxdriver().setup();
                FirefoxOptions firefoxOptions = new FirefoxOptions();
                firefoxOptions.addArguments("--start-maximized");
                return new FirefoxDriver(firefoxOptions);

            case "edge":
                WebDriverManager.edgedriver().setup();
                EdgeOptions edgeOptions = new EdgeOptions();
                edgeOptions.addArguments("--start-maximized");
                return new EdgeDriver(edgeOptions);

            default:
                throw new IllegalArgumentException(
                    "[BaseTest] Unsupported browser: '" + browser + "'\n" +
                    "Valid options: chrome, firefox, edge"
                );
        }
    }

    private void applyTimeouts() {
        int implicitWait = ConfigReader.getIntProperty("implicit.wait");
        int pageLoadTime = ConfigReader.getIntProperty("page.load.timeout");
        int explicitWait = ConfigReader.getIntProperty("explicit.wait");

        driver.manage().timeouts()
            .implicitlyWait(Duration.ofSeconds(implicitWait));
        driver.manage().timeouts()
            .pageLoadTimeout(Duration.ofSeconds(pageLoadTime));
        driver.manage().timeouts()
            .scriptTimeout(Duration.ofSeconds(explicitWait));

        System.out.println(
            "[BaseTest] Timeouts → implicit: " + implicitWait +
            "s | pageLoad: " + pageLoadTime +
            "s | script: " + explicitWait + "s"
        );
    }

    protected void takeScreenshot(String fileName) {
        try {
            org.openqa.selenium.TakesScreenshot ts =
                (org.openqa.selenium.TakesScreenshot) driver;
            java.io.File source = ts.getScreenshotAs(
                org.openqa.selenium.OutputType.FILE
            );
            String dest = System.getProperty("user.dir") +
                          "/screenshots/" + fileName + ".png";
            org.apache.commons.io.FileUtils.copyFile(
                source, new java.io.File(dest)
            );
            System.out.println("[BaseTest] Screenshot saved: " + dest);
        } catch (Exception e) {
            System.out.println("[BaseTest] Screenshot failed: " + e.getMessage());
        }
    }

    protected void hardWait(int seconds) {
        try {
            Thread.sleep(seconds * 1000L);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    protected String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    protected String getCurrentTitle() {
        return driver.getTitle();
    }
}