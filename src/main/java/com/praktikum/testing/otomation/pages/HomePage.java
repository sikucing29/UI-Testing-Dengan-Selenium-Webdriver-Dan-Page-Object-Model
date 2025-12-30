package com.praktikum.testing.otomation.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.By;
import org.openqa.selenium.Alert;
import org.openqa.selenium.TimeoutException;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import org.openqa.selenium.JavascriptExecutor;

import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.time.Duration;
import java.util.List;
import java.util.ArrayList;


import java.util.List;

/**
 * Page Object untuk halaman Home
 * URL: http://demowebshop.tricentis.com/
 */
public class HomePage extends BasePage {

    // ================= LOCATORS =================

    @FindBy(className = "header-logo")
    private WebElement logo;

    @FindBy(id = "small-searchterms")
    private WebElement searchBox;

    @FindBy(css = "input[value='Search']")
    private WebElement searchButton;

    @FindBy(className = "product-item")
    private List<WebElement> products;

    @FindBy(css = ".product-box-add-to-cart-button")
    private List<WebElement> addToCartButtons;

    @FindBy(id = "topcartlink")
    private WebElement cartLink;

    @FindBy(className = "cart-qty")
    private WebElement cartQuantity;

    @FindBy(linkText = "Log in")
    private WebElement loginLink;

    @FindBy(linkText = "Register")
    private WebElement registerLink;

    @FindBy(className = "ico-account")
    private WebElement accountLink;

    @FindBy(className = "ico-logout")
    private WebElement logoutLink;

    @FindBy(className = "product-title")
    private List<WebElement> productTitles;

    @FindBy(className = "result")
    private WebElement searchResult;

    // ================= CONSTRUCTOR =================

    public HomePage(WebDriver driver) {
        super(driver);
    }

    // ================= PAGE ACTIONS =================

    /** Buka halaman home */
    public void goToHomePage() {
        driver.get("http://demowebshop.tricentis.com/");
        wait.until(ExpectedConditions.visibilityOf(logo));
    }

    /** Search produk */
    public void search(String keyword) {
        enterText(searchBox, keyword);
        click(searchButton);
    }

    /** Tambah produk ke cart berdasarkan index */
    public void addToCart(int productIndex) {
        if (productIndex >= 0 && productIndex < addToCartButtons.size()) {
            click(addToCartButtons.get(productIndex));
        }
    }

    /** Buka halaman cart */
    /** Buka halaman cart dengan handle notification */
    public void goToCart() {
        try {
            // 1. Tutup notifikasi jika ada
            closeNotificationIfPresent();

            // 2. Tunggu cart link clickable
            waitForClickable(cartLink);

            // 3. Klik dengan JavaScript untuk menghindari interception
            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript("arguments[0].click();", cartLink);

            // 4. Tunggu halaman cart load
            wait.until(ExpectedConditions.urlContains("/cart"));
        } catch (Exception e) {
            System.out.println("Error in goToCart: " + e.getMessage());
            // Fallback: direct URL
            driver.get("http://demowebshop.tricentis.com/cart");
        }
    }

    /** Method untuk menutup notifikasi sukses */
    private void closeNotificationIfPresent() {
        try {
            // Tunggu notifikasi muncul
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(3));
            shortWait.until(ExpectedConditions.presenceOfElementLocated(
                    By.cssSelector(".bar-notification.success")
            ));

            // Cari tombol close dalam notifikasi
            WebElement notification = driver.findElement(By.cssSelector(".bar-notification.success"));
            WebElement closeButton = notification.findElement(By.cssSelector(".close"));

            if (closeButton.isDisplayed()) {
                closeButton.click();
                // Tunggu notifikasi hilang
                shortWait.until(ExpectedConditions.invisibilityOf(notification));
            }
        } catch (Exception e) {
            // Tidak ada notifikasi, lanjutkan
        }
    }

    // ================= VERIFICATION METHODS =================

    /** Ambil jumlah item di cart */
    public String getCartItemCount() {
        try {
            return getText(cartQuantity);
        } catch (Exception e) {
            return "0";
        }
    }

    /** Cek apakah user sudah login */
    /** Cek apakah user sudah login dengan multiple checks */
    public boolean isUserLoggedIn() {
        Map<String, Boolean> status = getLoginStatus();

        // Login jika: ada accountLink ATAU ada logoutLink ATAU ada welcomeText
        boolean isLoggedIn = status.get("accountLink") ||
                status.get("logoutLink") ||
                status.get("hasWelcomeText");

        // Log untuk debugging
        if (!isLoggedIn) {
            System.out.println("Login status details: " + status);
            System.out.println("Current URL: " + driver.getCurrentUrl());
        }

        return isLoggedIn;
    }

    /** Ambil jumlah hasil search */
    /** Ambil jumlah hasil search dengan metode yang lebih robust */
    public int getSearchResultCount() {
        try {
            // Tunggu halaman stabil
            Thread.sleep(1500);

            // Coba beberapa cara untuk mendapatkan jumlah hasil

            // Cara 1: Cari elemen product-item langsung
            List<WebElement> products = driver.findElements(
                    By.xpath("//div[contains(@class, 'product-item') or contains(@class, 'item-box')]")
            );

            // Filter hanya yang visible
            int visibleCount = 0;
            for (WebElement product : products) {
                try {
                    if (product.isDisplayed()) {
                        visibleCount++;
                    }
                } catch (StaleElementReferenceException e) {
                    // Skip elemen yang stale
                    continue;
                }
            }

            if (visibleCount > 0) {
                return visibleCount;
            }

            // Cara 2: Cek apakah ada pesan "no products found"
            String pageText = driver.findElement(By.tagName("body")).getText();
            if (pageText.contains("No products") || pageText.contains("no products")) {
                return 0;
            }

            // Cara 3: Gunakan JavaScript sebagai fallback
            JavascriptExecutor js = (JavascriptExecutor) driver;
            String script =
                    "var items = document.querySelectorAll('.product-item, .item-box');" +
                            "var count = 0;" +
                            "for (var i = 0; i < items.length; i++) {" +
                            "    if (items[i].offsetWidth > 0 && items[i].offsetHeight > 0) {" +
                            "        count++;" +
                            "    }" +
                            "}" +
                            "return count;";

            Long jsCount = (Long) js.executeScript(script);
            return jsCount.intValue();

        } catch (Exception e) {
            System.out.println("Error getting search result count: " + e.getMessage());
            return 0;
        }
    }

    /** Ambil judul produk berdasarkan index */
    /** Ambil judul produk berdasarkan index dengan handle stale element */
    public String getProductTitle(int index) {
        try {
            // Tunggu sebentar untuk memastikan halaman stabil
            Thread.sleep(1000);

            // Cari elemen segar setiap kali (tidak menggunakan cache dari @FindBy)
            List<WebElement> freshTitles = driver.findElements(
                    By.xpath("//*[contains(@class, 'product-title') or contains(@class, 'product-name')]")
            );

            if (index >= 0 && index < freshTitles.size()) {
                try {
                    return freshTitles.get(index).getText().trim();
                } catch (StaleElementReferenceException e) {
                    // Jika elemen stale, cari ulang
                    freshTitles = driver.findElements(
                            By.xpath("//*[contains(@class, 'product-title') or contains(@class, 'product-name')]")
                    );
                    if (index < freshTitles.size()) {
                        return freshTitles.get(index).getText().trim();
                    }
                }
            }
            return "";
        } catch (Exception e) {
            System.out.println("Error getting product title at index " + index + ": " + e.getMessage());
            return "";
        }
    }

    /** Klik produk berdasarkan index */
    public void clickProduct(int index) {
        if (index >= 0 && index < productTitles.size()) {
            click(productTitles.get(index));
        }
    }

    /** Ambil pesan hasil search */
    public String getSearchMessage() {
        try {
            return getText(searchResult);
        } catch (Exception e) {
            return "";
        }
    }

    // ================= LOGIN STATUS METHODS =================

    /** Ambil status login dengan detail */
    public Map<String, Boolean> getLoginStatus() {
        Map<String, Boolean> status = new HashMap<>();

        try {
            // Cek keberadaan berbagai indikator login
            status.put("accountLink", isDisplayed(accountLink));
            status.put("logoutLink", isDisplayed(logoutLink));
            status.put("loginLink", isDisplayed(loginLink));

            // Cek apakah ada teks welcome
            try {
                List<WebElement> welcomeElements = driver.findElements(
                        By.xpath("//*[contains(translate(text(), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'welcome') or " +
                                "contains(translate(text(), 'ABCDEFGHIJKLMNOPQRSTUVWXYZ', 'abcdefghijklmnopqrstuvwxyz'), 'hello')]")
                );
                boolean hasWelcomeText = false;
                for (WebElement element : welcomeElements) {
                    if (element.isDisplayed()) {
                        hasWelcomeText = true;
                        break;
                    }
                }
                status.put("hasWelcomeText", hasWelcomeText);
            } catch (Exception e) {
                status.put("hasWelcomeText", false);
            }

            // Cek URL untuk indikator login
            String currentUrl = driver.getCurrentUrl().toLowerCase();
            status.put("isOnAccountPage", currentUrl.contains("/customer") ||
                    currentUrl.contains("/account") ||
                    currentUrl.contains("/profile"));

            // Cek cookies (via JavaScript)
            try {
                JavascriptExecutor js = (JavascriptExecutor) driver;
                String cookies = (String) js.executeScript("return document.cookie;");
                status.put("hasAuthCookie", cookies.contains("Nop.customer") ||
                        cookies.contains(".ASPXAUTH") ||
                        cookies.contains("authentication"));
            } catch (Exception e) {
                status.put("hasAuthCookie", false);
            }

        } catch (Exception e) {
            // Jika terjadi error, set semua ke false
            status.put("accountLink", false);
            status.put("logoutLink", false);
            status.put("loginLink", false);
            status.put("hasWelcomeText", false);
            status.put("isOnAccountPage", false);
            status.put("hasAuthCookie", false);
        }

        return status;
    }

    /** Fast add to cart dengan minimal delay */
    public void addToCartFast(int productIndex) {
        if (productIndex >= 0 && productIndex < addToCartButtons.size()) {
            // Click via JavaScript for speed
            WebElement button = addToCartButtons.get(productIndex);
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", button);

            // Minimal verification
            wait.until(driver -> {
                try {
                    return !getCartItemCount().equals("0");
                } catch (Exception e) {
                    return false;
                }
            });
        }
    }

    /** Go to cart dengan lebih cepat */
    public void goToCartFast() {
        // Navigate langsung ke URL cart
        driver.get("http://demowebshop.tricentis.com/cart");
        // Skip logo wait
        wait.until(ExpectedConditions.urlContains("/cart"));
    }

}
