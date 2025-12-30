package com.praktikum.testing.otomation.test.demo;

import com.praktikum.testing.otomation.pages.demo.LoginPage;
import com.praktikum.testing.otomation.pages.demo.SecurePage;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;


public class LoginTestWithPOM {

    private WebDriver driver;
    private LoginPage loginPage;
    private SecurePage securePage;

    @BeforeMethod
    public void setUp() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();

        // Initialize Page Objects
        loginPage = new LoginPage(driver);
        securePage = new SecurePage(driver);
    }

    @Test(priority = 1)
    public void testSuccessfulLogin() {
        System.out.println("\n=== TEST: Successful Login with POM ===");

        // Navigate to login page
        loginPage.navigateToLoginPage();
        System.out.println("Navigated to login page");

        // Verify login page
        Assert.assertTrue(loginPage.isLoginButtonDisplayed(),
                "Login button should be displayed");
        Assert.assertEquals(loginPage.getPageHeading(), "Login Page");
        System.out.println("Login page verified");

        // Perform login
        loginPage.login("tomsmith", "SuperSecretPassword!");
        System.out.println("Entered credentials and clicked login");

        // TAMBAHKAN WAIT EXPLICIT DI SINI
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        // Tunggu URL mengandung "secure" atau tunggu elemen secure page
        wait.until(ExpectedConditions.urlContains("/secure"));

        // Atau tunggu elemen yang unik di secure page muncul
        wait.until(ExpectedConditions.presenceOfElementLocated(
                By.cssSelector("div.flash.success, h2, #flash")));

        // Verifikasi secure page dengan multiple checks
        boolean isSecurePage = securePage.isOnSecurePage();
        System.out.println("Is on secure page: " + isSecurePage);
        System.out.println("Current URL: " + driver.getCurrentUrl());

        // Jika masih gagal, coba verifikasi dengan cara lain:
        if (!isSecurePage) {
            // Cek URL secara langsung
            isSecurePage = driver.getCurrentUrl().contains("/secure");
            System.out.println("URL check: " + isSecurePage);

            // Cek elemen secara langsung
            try {
                WebElement flash = driver.findElement(By.id("flash"));
                isSecurePage = flash.getText().contains("You logged into");
                System.out.println("Flash message check: " + isSecurePage);
            } catch (Exception e) {
                System.out.println("Flash element not found");
            }
        }

        Assert.assertTrue(isSecurePage, "Should navigate to secure page");

        // Verifikasi lainnya
        Assert.assertEquals(securePage.getPageHeading(), "Secure Area");

        String flashMessage = securePage.getFlashMessage();
        Assert.assertTrue(flashMessage.contains("You logged into a secure area!"),
                "Flash message incorrect: " + flashMessage);

        Assert.assertTrue(securePage.isLogoutButtonDisplayed(),
                "Logout button should be displayed");

        System.out.println("Secure page verified");
        System.out.println("TEST PASSED\n");
    }

    @Test(priority = 2)
    public void testInvalidUsername() {
        System.out.println("\n=== TEST: Invalid Username with POM ===");

        loginPage.navigateToLoginPage();
        loginPage.login("invaliduser", "SuperSecretPassword!");

        String flashMessage = loginPage.getFlashMessage();
        Assert.assertTrue(flashMessage.contains("Your username is invalid!"));
        Assert.assertTrue(loginPage.getCurrentUrl().contains("/login"));

        System.out.println("Error message verified: " + flashMessage);
        System.out.println("TEST PASSED\n");
    }

    @Test(priority = 3)
    public void testInvalidPassword() {
        System.out.println("\n=== TEST: Invalid Password with POM ===");

        loginPage.navigateToLoginPage();
        loginPage.login("tomsmith", "wrongpassword");

        String flashMessage = loginPage.getFlashMessage();
        Assert.assertTrue(flashMessage.contains("Your password is invalid!"));

        System.out.println("Error message verified: " + flashMessage);
        System.out.println("TEST PASSED\n");
    }

    @Test(priority = 4)
    public void testEmptyCredentials() {
        System.out.println("\n=== TEST: Empty Credentials with POM ===");

        loginPage.navigateToLoginPage();
        loginPage.login("", "");

        String flashMessage = loginPage.getFlashMessage();
        Assert.assertTrue(flashMessage.contains("Your username is invalid!"));

        System.out.println("Error message verified");
        System.out.println("TEST PASSED\n");
    }

    @Test(priority = 5)
    public void testLoginLogoutFlow() {
        System.out.println("\n=== TEST: Complete Login-Logout Flow with POM ===");

        // Login
        loginPage.navigateToLoginPage();
        loginPage.login("tomsmith", "SuperSecretPassword!");
        Assert.assertTrue(securePage.isOnSecurePage());
        System.out.println("Successfully logged in");

        // Logout
        securePage.clickLogoutButton();
        System.out.println("Clicked logout button");

        // Verify back to login page
        Assert.assertTrue(loginPage.getCurrentUrl().contains("/login"));

        String flashMessage = loginPage.getFlashMessage();
        Assert.assertTrue(flashMessage
                .contains("You logged out of the secure area!"));

        System.out.println("Successfully logged out");
        System.out.println("Flash message: " + flashMessage);
        System.out.println("TEST PASSED\n");
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            driver.quit();
        }
    }
}
