package com.praktikum.testing.otomation.utils;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;


import java.time.Duration;
import java.util.List;

public class LoginDebugger {

    private WebDriver driver;
    private WebDriverWait wait;
    private ExtentTest test;

    public LoginDebugger(WebDriver driver, ExtentTest test) {
        this.driver = driver;
        this.test = test; // ← INI YANG SELAMA INI HILANG
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void captureLoginState(String testName) {
        System.out.println("\n=== LOGIN DEBUG FOR: " + testName + " ===");

        // 1. Capture URL
        System.out.println("1. Current URL: " + driver.getCurrentUrl());

        // 2. Capture page title
        System.out.println("2. Page Title: " + driver.getTitle());

        // 3. Capture all links in header
        try {
            List<WebElement> headerLinks = driver.findElements(
                    By.cssSelector("div.header-links a, .header .links a, header a")
            );
            System.out.println("\n3. Header Links (" + headerLinks.size() + "):");
            for (WebElement link : headerLinks) {
                if (link.isDisplayed()) {
                    System.out.println("   - " + link.getText() + " (href: " + link.getAttribute("href") + ")");
                }
            }
        } catch (Exception e) {
            System.out.println("3. Error getting header links: " + e.getMessage());
        }

        // 4. Capture any welcome messages
        try {
            List<WebElement> welcomeMessages = driver.findElements(
                    By.xpath("//*[contains(translate(text(), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'welcome') or " +
                            "contains(translate(text(), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'hello') or " +
                            "contains(translate(text(), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'hi,')]")
            );
            System.out.println("\n4. Welcome Messages (" + welcomeMessages.size() + "):");
            for (WebElement msg : welcomeMessages) {
                if (msg.isDisplayed()) {
                    System.out.println("   - " + msg.getText());
                }
            }
        } catch (Exception e) {
            System.out.println("4. Error getting welcome messages: " + e.getMessage());
        }

        // 5. Capture cookies
        System.out.println("\n5. Cookies:");
        for (Cookie cookie : driver.manage().getCookies()) {
            System.out.println("   - " + cookie.getName() + ": " + cookie.getValue());
        }

        // 6. Capture page source (first 1000 chars)
        try {
            String pageSource = driver.getPageSource();
            System.out.println("\n6. Page Source (first 1000 chars):");
            System.out.println(pageSource.substring(0, Math.min(1000, pageSource.length())));
        } catch (Exception e) {
            System.out.println("6. Error getting page source: " + e.getMessage());
        }

        // 7. Screenshot
        try {
            String screenshotPath = ScreenshotUtil.captureScreenshot(driver, "debug_" + testName);
            System.out.println("\n7. Screenshot saved: " + screenshotPath);
        } catch (Exception e) {
            System.out.println("7. Error taking screenshot: " + e.getMessage());
        }

        System.out.println("=== END DEBUG ===\n");
    }

    public void tryAllLoginIndicators() {
        System.out.println("\n=== TRYING ALL LOGIN INDICATORS ===");

        String[] selectors = {
                ".ico-logout", ".logout", "[href*='logout']", "a:contains('Log out')",
                ".ico-account", ".account", "[href*='customer']", "[href*='account']",
                ".header-links", ".welcome", ".customer-name", ".user-name",
                "//a[contains(text(), 'Log out')]",
                "//a[contains(text(), 'My account')]",
                "//*[contains(text(), 'Welcome')]",
                "//*[contains(text(), 'Hello')]"
        };

        for (String selector : selectors) {
            try {
                List<WebElement> elements;
                if (selector.startsWith("//")) {
                    elements = driver.findElements(By.xpath(selector));
                } else {
                    elements = driver.findElements(By.cssSelector(selector));
                }

                if (!elements.isEmpty()) {
                    for (WebElement el : elements) {
                        if (el.isDisplayed()) {
                            System.out.println("FOUND: " + selector);
                            System.out.println("  Text: '" + el.getText() + "'");
                            System.out.println("  HTML: " + el.getAttribute("outerHTML").substring(0, Math.min(100, el.getAttribute("outerHTML").length())));
                        }
                    }
                }
            } catch (Exception e) {
                // Ignore
            }
        }

        System.out.println("=== END INDICATORS ===\n");
    }
    // ================= HELPER METHODS =================

    /** Method untuk login dengan credentials yang valid */
    public boolean performLogin() {
        test.log(Status.INFO, "Mencoba login...");

        try {
            // Buka halaman login
            driver.get("http://demowebshop.tricentis.com/login");

            // Gunakan credentials yang diketahui valid
            String email = "jinahap661@fermiro.com";
            String password = "123456";

            // Isi form login
            driver.findElement(By.id("Email")).sendKeys(email);
            driver.findElement(By.id("Password")).sendKeys(password);
            driver.findElement(By.cssSelector("input[value='Log in']")).click();

            // Tunggu dan verifikasi login berhasil
            return waitForLoginSuccess(5000);

        } catch (Exception e) {
            test.log(Status.WARNING, "Login error: " + e.getMessage());
            return false;
        }
    }

    /** Tunggu hingga login berhasil */
    public boolean waitForLoginSuccess(int timeoutMs) {
        long startTime = System.currentTimeMillis();

        while (System.currentTimeMillis() - startTime < timeoutMs) {
            try {
                // Cek beberapa indikator login berhasil
                if (checkIfLoggedIn()) {
                    return true;
                }

                // Cek jika ada error
                try {
                    WebElement error = driver.findElement(By.cssSelector(".validation-summary-errors"));
                    if (error.isDisplayed()) {
                        test.log(Status.INFO, "Login error: " + error.getText());
                        return false;
                    }
                } catch (Exception e) {
                    // No error element
                }

                Thread.sleep(200);

            } catch (Exception e) {
                // Continue checking
            }
        }

        return false;
    }

    /** Cek apakah user sudah login */
    public boolean checkIfLoggedIn() {
        try {
            // Cek logout link
            List<WebElement> logoutLinks = driver.findElements(
                    By.xpath("//a[contains(text(), 'Log out')]")
            );

            for (WebElement link : logoutLinks) {
                if (link.isDisplayed()) {
                    test.log(Status.INFO, "Logout link ditemukan, user sudah login");
                    return true;
                }
            }

            // Cek account link
            List<WebElement> accountLinks = driver.findElements(
                    By.xpath("//a[contains(text(), 'My account') or contains(@href, 'customer')]")
            );

            for (WebElement link : accountLinks) {
                if (link.isDisplayed()) {
                    test.log(Status.INFO, "Account link ditemukan, user sudah login");
                    return true;
                }
            }

            return false;

        } catch (Exception e) {
            test.log(Status.INFO, "Error checking login status: " + e.getMessage());
            return false;
        }
    }

    /** Lakukan logout */
    public void performLogout() {
        test.log(Status.INFO, "Melakukan logout...");

        try {
            // Cari dan klik logout link
            List<WebElement> logoutLinks = driver.findElements(
                    By.xpath("//a[contains(text(), 'Log out')]")
            );

            if (!logoutLinks.isEmpty()) {
                logoutLinks.get(0).click();
                test.log(Status.INFO, "Klik logout link");

                // Tunggu proses logout
                Thread.sleep(1000);
            } else {
                // Jika tidak ada logout link, mungkin sudah logout
                test.log(Status.WARNING, "Logout link tidak ditemukan");
            }

        } catch (Exception e) {
            test.log(Status.WARNING, "Error during logout: " + e.getMessage());
        }
    }

    /** Cek apakah user sudah logout */
    public boolean checkIfLoggedOut() {
        try {
            // Tunggu sebentar untuk memastikan proses logout selesai
            Thread.sleep(1000);

            // Cek login link muncul
            List<WebElement> loginLinks = driver.findElements(
                    By.xpath("//a[contains(text(), 'Log in') or contains(@href, '/login')]")
            );

            for (WebElement link : loginLinks) {
                if (link.isDisplayed()) {
                    test.log(Status.INFO, "Login link ditemukan, user sudah logout");
                    return true;
                }
            }

            // Cek apakah logout link tidak ada
            List<WebElement> logoutLinks = driver.findElements(
                    By.xpath("//a[contains(text(), 'Log out')]")
            );

            boolean logoutLinkFound = false;
            for (WebElement link : logoutLinks) {
                if (link.isDisplayed()) {
                    logoutLinkFound = true;
                    break;
                }
            }

            if (!logoutLinkFound) {
                test.log(Status.INFO, "Logout link tidak ditemukan, user sudah logout");
                return true;
            }

            return false;

        } catch (Exception e) {
            test.log(Status.WARNING, "Error checking logout status: " + e.getMessage());
            return false;
        }
    }
}