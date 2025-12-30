package com.praktikum.testing.otomation.test.demo;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import java.time.Duration;


import java.util.Set;

public class NavigationAndWindowDemo {

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeMethod(alwaysRun = true)  // TAMBAHKAN alwaysRun = true
    public void setUp() {
        System.out.println("=== SETUP METHOD EXECUTING ===");
        try {
            WebDriverManager.chromedriver().setup();
            driver = new ChromeDriver();
            driver.manage().window().maximize();
            wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
            System.out.println("Setup completed successfully");
        } catch (Exception e) {
            System.err.println("Setup failed: " + e.getMessage());
            throw e;
        }
    }

    @Test
    public void demonstrateNavigation() {

        System.out.println("\n=== NAVIGATION COMMANDS ===");

        // Navigate to page
        driver.get("https://the-internet.herokuapp.com/");
        System.out.println("Navigated to homepage");
        System.out.println("Current URL: " + driver.getCurrentUrl());

        // Click on a link
        driver.findElement(By.linkText("Form Authentication")).click();
        System.out.println("Clicked Form Authentication link");
        System.out.println("Current URL: " + driver.getCurrentUrl());

        // Navigate back
        driver.navigate().back();
        System.out.println("Navigated back");
        System.out.println("Current URL: " + driver.getCurrentUrl());

        // Navigate forward
        driver.navigate().forward();
        System.out.println("Navigated forward");
        System.out.println("Current URL: " + driver.getCurrentUrl());

        // Refresh page
        driver.navigate().refresh();
        System.out.println("Page refreshed");

        // Navigate to specific URL
        driver.navigate().to("https://the-internet.herokuapp.com/dropdown");
        System.out.println("Navigated to dropdown page");
        System.out.println("Current URL: " + driver.getCurrentUrl());

        System.out.println("\nNavigation test PASSED\n");
    }

    @Test
    public void demonstrateMultipleWindows() {

        System.out.println("\n=== MULTIPLE WINDOWS HANDLING ===");

        // Navigate to multiple windows page
        driver.get("https://the-internet.herokuapp.com/windows");

        // Store original window handle
        String originalWindow = driver.getWindowHandle();
        System.out.println("Original window handle: " + originalWindow);

        // Verify only one window is open
        Assert.assertEquals(driver.getWindowHandles().size(), 1);

        // Click link to open new window
        driver.findElement(By.linkText("Click Here")).click();
        System.out.println("Clicked to open new window");

        // Wait for new window
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // Get all window handles
        Set<String> allWindows = driver.getWindowHandles();
        System.out.println("Total windows open: " + allWindows.size());

        // Switch to new window
        for (String windowHandle : allWindows) {
            if (!windowHandle.equals(originalWindow)) {
                driver.switchTo().window(windowHandle);
                System.out.println("Switched to new window");
                break;
            }
        }

        // Verify new window content
        String newWindowText =
                driver.findElement(By.tagName("h3")).getText();
        System.out.println("New window heading: " + newWindowText);
        Assert.assertEquals(newWindowText, "New Window");

        // Close new window
        driver.close();
        System.out.println("Closed new window");

        // Switch back to original window
        driver.switchTo().window(originalWindow);
        System.out.println("Switched back to original window");

        // Verify we're back on original page
        String originalHeading =
                driver.findElement(By.tagName("h3")).getText();
        Assert.assertEquals(originalHeading, "Opening a new window");

        System.out.println("\nMultiple windows test PASSED\n");
    }

    @Test
    public void demonstrateIframes() {
        System.out.println("\n=== IFRAME HANDLING (NO-CLICK VERSION) ===");

        // Navigasi
        driver.get("https://the-internet.herokuapp.com/iframe");

        // Langsung switch ke iframe tanpa tunggu (karena halaman sederhana)
        driver.switchTo().frame("mce_0_ifr");

        // PAKAI JAVASCRIPT UNTUK SEMUANYA
        JavascriptExecutor js = (JavascriptExecutor) driver;
        String expectedText = "Testing iframe interaction with Selenium!";

        // Eksekusi semuanya dalam 1 script
        js.executeScript(
                "var editor = document.getElementById('tinymce');" +
                        "editor.innerHTML = '<p>" + expectedText + "</p>';" +
                        "return editor.innerText;"
        );

        // Verifikasi dengan getText biasa (sekarang harusnya berfungsi)
        String actualText = driver.findElement(By.id("tinymce")).getText();
        System.out.println("Text dari getText(): '" + actualText + "'");

        // Jika masih kosong, coba alternatif
        if (actualText.isEmpty()) {
            actualText = (String) js.executeScript(
                    "return document.getElementById('tinymce').innerText;"
            );
        }

        Assert.assertTrue(
                actualText.contains(expectedText),
                "Expected: '" + expectedText + "', Actual: '" + actualText + "'"
        );

        // Kembali ke main content
        driver.switchTo().defaultContent();

        System.out.println("\nIframe test PASSED\n");
    }

    // HELPER METHOD UNTUK MENGAMBIL TEKS DARI TINYMCE EDITOR
    private String getEditorText(WebElement editor) {
        // Coba beberapa cara karena TinyMCE bisa menggunakan innerHTML, innerText, atau textContent
        try {
            // Cara 1: getText() biasa
            String text = editor.getText();
            if (!text.trim().isEmpty()) {
                return text;
            }

            // Cara 2: JavaScript innerText (lebih reliable untuk contentEditable)
            text = (String) ((JavascriptExecutor) driver).executeScript(
                    "return arguments[0].innerText || arguments[0].textContent;",
                    editor
            );

            // Cara 3: JavaScript innerHTML jika masih kosong
            if (text == null || text.trim().isEmpty()) {
                text = (String) ((JavascriptExecutor) driver).executeScript(
                        "return arguments[0].innerHTML;",
                        editor
                );
            }

            return text != null ? text.trim() : "";
        } catch (Exception e) {
            return "";
        }
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        System.out.println("=== TEARDOWN METHOD EXECUTING ===");
        if (driver != null) {
            try {
                Thread.sleep(1000);
                driver.quit();
                System.out.println("Driver quit successfully");
            } catch (Exception e) {
                System.err.println("Error during teardown: " + e.getMessage());
            }
        }
    }
}
