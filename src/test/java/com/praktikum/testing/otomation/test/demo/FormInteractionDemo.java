package com.praktikum.testing.otomation.test.demo;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;

public class FormInteractionDemo {

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeMethod
    public void setUp() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        // INISIALISASI WAIT DI SINI!
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @Test
    public void testSuccessfulLogin() {
        System.out.println("\n=== TEST: SUCCESSFUL LOGIN ===");

        try {
            // Navigate to login page
            driver.get("https://the-internet.herokuapp.com/login");
            System.out.println("Navigated to login page");

            // Find and interact with username field
            WebElement usernameField = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.id("username"))
            );
            usernameField.clear();
            usernameField.sendKeys("tomsmith");
            System.out.println("Entered username: tomsmith");

            // Find and interact with password field
            WebElement passwordField = driver.findElement(By.id("password"));
            passwordField.clear();
            passwordField.sendKeys("SuperSecretPassword!");
            System.out.println("Entered password");

            // Find and click login button
            WebElement loginButton = driver.findElement(
                    By.cssSelector("button[type='submit']")
            );
            loginButton.click();
            System.out.println("Clicked login button");

            // Wait for redirect and verify success message
            wait.until(ExpectedConditions.urlContains("/secure"));

            // Find success message with multiple fallbacks
            WebElement successMessage = null;

            try {
                // Try to find by ID first
                successMessage = wait.until(
                        ExpectedConditions.visibilityOfElementLocated(By.id("flash"))
                );
            } catch (Exception e1) {
                try {
                    // Try by class name
                    successMessage = wait.until(
                            ExpectedConditions.visibilityOfElementLocated(By.className("flash"))
                    );
                } catch (Exception e2) {
                    // Try by CSS selector
                    successMessage = wait.until(
                            ExpectedConditions.visibilityOfElementLocated(
                                    By.cssSelector(".flash, #flash")
                            )
                    );
                }
            }

            String messageText = successMessage.getText();
            System.out.println("Success message: " + messageText);

            // Assertions
            Assert.assertTrue(
                    messageText.contains("You logged into a secure area!"),
                    "Success message should be displayed. Actual: " + messageText
            );

            Assert.assertTrue(
                    driver.getCurrentUrl().contains("/secure"),
                    "URL should change to secure page"
            );

            System.out.println("Login test PASSED\n");

        } catch (Exception e) {
            System.out.println("Test FAILED: " + e.getMessage());
            System.out.println("Current URL: " + driver.getCurrentUrl());
            System.out.println("Page title: " + driver.getTitle());
            throw e;
        }
    }

    @Test
    public void testInvalidLogin() {
        System.out.println("\n=== TEST: INVALID LOGIN ===");

        try {
            driver.get("https://the-internet.herokuapp.com/login");

            // Enter invalid credentials
            WebElement usernameField = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.id("username"))
            );
            usernameField.sendKeys("invaliduser");

            WebElement passwordField = driver.findElement(By.id("password"));
            passwordField.sendKeys("wrongpassword");

            WebElement loginButton = driver.findElement(
                    By.cssSelector("button[type='submit']")
            );
            loginButton.click();

            // Wait for error message
            WebElement errorMessage = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.id("flash"))
            );
            String errorText = errorMessage.getText();
            System.out.println("Error message: " + errorText);

            Assert.assertTrue(
                    errorText.contains("Your username is invalid!"),
                    "Error message should be displayed for invalid credentials. Actual: " + errorText
            );

            System.out.println("Invalid login test PASSED\n");

        } catch (Exception e) {
            System.out.println("Test FAILED: " + e.getMessage());
            System.out.println("Current URL: " + driver.getCurrentUrl());
            throw e;
        }
    }

    @Test
    public void testEmptyFormSubmission() {
        System.out.println("\n=== TEST: EMPTY FORM SUBMISSION ===");

        try {
            driver.get("https://the-internet.herokuapp.com/login");

            // Submit without entering credentials
            WebElement loginButton = wait.until(
                    ExpectedConditions.elementToBeClickable(By.cssSelector("button[type='submit']"))
            );
            loginButton.click();

            // Wait for error message
            WebElement errorMessage = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.id("flash"))
            );

            Assert.assertTrue(
                    errorMessage.isDisplayed(),
                    "Error message should be displayed"
            );

            String errorText = errorMessage.getText();
            System.out.println("Error message: " + errorText);

            System.out.println("Empty form test PASSED\n");

        } catch (Exception e) {
            System.out.println("Test FAILED: " + e.getMessage());
            throw e;
        }
    }

    @Test
    public void demonstrateFormElements() {
        System.out.println("\n=== DEMONSTRATING FORM ELEMENTS ===");

        try {
            // Navigate to input page
            driver.get("https://the-internet.herokuapp.com/inputs");

            // Wait for input field
            WebElement inputField = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.tagName("input"))
            );

            // Enter numeric value
            inputField.sendKeys("12345");
            System.out.println("Entered number: 12345");

            // Clear and enter new value
            inputField.clear();
            inputField.sendKeys("67890");
            System.out.println("Cleared and entered new number: 67890");

            // Get input value
            String value = inputField.getAttribute("value");
            Assert.assertEquals(value, "67890", "Input value should match");

            System.out.println("Verified input value: " + value);
            System.out.println("Form elements test PASSED\n");

        } catch (Exception e) {
            System.out.println("Test FAILED: " + e.getMessage());
            throw e;
        }
    }

    @Test
    public void demonstrateCheckboxes() {
        System.out.println("\n=== DEMONSTRATING CHECKBOXES ===");

        try {
            driver.get("https://the-internet.herokuapp.com/checkboxes");

            // Wait for checkboxes
            WebElement checkbox1 = wait.until(
                    ExpectedConditions.presenceOfElementLocated(
                            By.xpath("(//input[@type='checkbox'])[1]")
                    )
            );
            WebElement checkbox2 = driver.findElement(
                    By.xpath("(//input[@type='checkbox'])[2]")
            );

            // Check initial state
            System.out.println("Checkbox 1 selected: " + checkbox1.isSelected());
            System.out.println("Checkbox 2 selected: " + checkbox2.isSelected());

            // Toggle checkboxes
            if (!checkbox1.isSelected()) {
                checkbox1.click();
                System.out.println("Checked checkbox 1");
            }

            if (checkbox2.isSelected()) {
                checkbox2.click();
                System.out.println("Unchecked checkbox 2");
            }

            // Verify changes
            Assert.assertTrue(checkbox1.isSelected(), "Checkbox 1 should be selected");
            Assert.assertFalse(checkbox2.isSelected(), "Checkbox 2 should be unselected");

            System.out.println("Checkbox test PASSED\n");

        } catch (Exception e) {
            System.out.println("Test FAILED: " + e.getMessage());
            throw e;
        }
    }

    @Test
    public void demonstrateDropdown() {
        System.out.println("\n=== DEMONSTRATING DROPDOWN ===");

        try {
            driver.get("https://the-internet.herokuapp.com/dropdown");

            // Wait for dropdown
            WebElement dropdownElement = wait.until(
                    ExpectedConditions.visibilityOfElementLocated(By.id("dropdown"))
            );
            Select dropdown = new Select(dropdownElement);

            // Select by visible text
            dropdown.selectByVisibleText("Option 1");
            System.out.println("Selected: Option 1");
            Assert.assertEquals(
                    dropdown.getFirstSelectedOption().getText(),
                    "Option 1"
            );

            // Select by value
            dropdown.selectByValue("2");
            System.out.println("Selected: Option 2 (by value)");
            Assert.assertEquals(
                    dropdown.getFirstSelectedOption().getText(),
                    "Option 2"
            );

            // Select by index
            dropdown.selectByIndex(1);
            System.out.println("Selected: Option 1 (by index)");

            // Get all options
            System.out.println("\nAll dropdown options:");
            dropdown.getOptions().forEach(
                    option -> System.out.println(" - " + option.getText())
            );

            System.out.println("\nDropdown test PASSED\n");

        } catch (Exception e) {
            System.out.println("Test FAILED: " + e.getMessage());
            throw e;
        }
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