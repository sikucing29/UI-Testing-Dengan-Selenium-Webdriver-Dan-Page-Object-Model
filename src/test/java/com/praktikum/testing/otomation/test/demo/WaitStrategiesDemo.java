package com.praktikum.testing.otomation.test.demo;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.Wait;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.NoSuchElementException;

public class WaitStrategiesDemo {

    private WebDriver driver;

    // ================= SETUP =================
    @BeforeMethod
    public void setup() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();
    }

    // ================= IMPLICIT WAIT =================
    @Test
    public void demonstrateImplicitWait() {
        System.out.println("\n=== IMPLICIT WAIT DEMO ===");

        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        System.out.println("Set implicit wait: 10 seconds");

        driver.get("https://the-internet.herokuapp.com/dynamic_loading/1");

        driver.findElement(By.cssSelector("#start button")).click();
        System.out.println("Clicked start button");

        // Explicit wait tetap dipakai untuk visibility
        WebDriverWait explicitWait = new WebDriverWait(driver, Duration.ofSeconds(10));
        WebElement finishText = explicitWait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("finish"))
        );

        System.out.println("Found finish element: " + finishText.getText());
        Assert.assertEquals(finishText.getText(), "Hello World!");

        // Reset implicit wait
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(0));
        System.out.println("\nImplicit wait test PASSED\n");
    }

    // ================= EXPLICIT WAIT =================
    @Test
    public void demonstrateExplicitWait() {
        System.out.println("\n=== EXPLICIT WAIT DEMO ===");

        driver.get("https://the-internet.herokuapp.com/dynamic_loading/1");

        driver.findElement(By.cssSelector("#start button")).click();
        System.out.println("Clicked start button");

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        System.out.println("Created explicit wait: 10 seconds");

        WebElement finishText = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("finish"))
        );

        System.out.println("Element became visible: " + finishText.getText());
        Assert.assertEquals(finishText.getText(), "Hello World!");

        System.out.println("\nExplicit wait test PASSED\n");
    }

    // ================= VARIOUS WAIT CONDITIONS =================
    @Test
    public void demonstrateExplicitWaitConditions() {
        System.out.println("\n=== VARIOUS WAIT CONDITIONS ===");

        driver.get("https://the-internet.herokuapp.com/dynamic_loading/2");

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

        driver.findElement(By.cssSelector("#start button")).click();

        // Presence
        System.out.println("\n1. Waiting for element presence");
        wait.until(ExpectedConditions.presenceOfElementLocated(By.id("finish")));
        System.out.println("Element present in DOM");

        // Visibility
        System.out.println("\n2. Waiting for element visibility");
        WebElement visibleElement = wait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("finish"))
        );
        System.out.println("Element visible: " + visibleElement.getText());

        // Navigate to login page
        System.out.println("\n3. Navigating to login page");
        driver.get("https://the-internet.herokuapp.com/login");

        wait.until(ExpectedConditions.titleContains("The Internet"));

        // Clickable
        System.out.println("\n4. Waiting for element clickable");
        wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.cssSelector("button[type='submit']")
                )
        );
        System.out.println("Element clickable");

        // Title
        System.out.println("\n5. Waiting for title");
        boolean titleContains = wait.until(
                ExpectedConditions.titleContains("The Internet")
        );
        System.out.println("Title contains 'The Internet': " + titleContains);

        // URL
        System.out.println("\n6. Waiting for URL");
        boolean urlContains = wait.until(
                ExpectedConditions.urlContains("login")
        );
        System.out.println("URL contains 'login': " + urlContains);

        // Text in element
        System.out.println("\n7. Waiting for text to be present");
        boolean textPresent = wait.until(
                ExpectedConditions.textToBePresentInElementLocated(
                        By.tagName("h2"), "Login Page"
                )
        );
        System.out.println("Text present: " + textPresent);

        // Enabled
        System.out.println("\n8. Waiting for element enabled");
        wait.until(
                ExpectedConditions.elementToBeClickable(By.id("username"))
        );
        System.out.println("Username field enabled");

        System.out.println("\nWait conditions test PASSED\n");
    }

    // ================= FLUENT WAIT =================
    @Test
    public void demonstrateFluentWait() {
        System.out.println("\n=== FLUENT WAIT DEMO ===");

        driver.get("https://the-internet.herokuapp.com/dynamic_loading/1");
        driver.findElement(By.cssSelector("#start button")).click();

        Wait<WebDriver> fluentWait = new FluentWait<>(driver)
                .withTimeout(Duration.ofSeconds(10))
                .pollingEvery(Duration.ofMillis(500))
                .ignoring(NoSuchElementException.class)
                .ignoring(org.openqa.selenium.StaleElementReferenceException.class);

        System.out.println("Created fluent wait");

        WebElement finishText = fluentWait.until(driver1 -> {
            WebElement element = driver1.findElement(By.id("finish"));
            if (element.isDisplayed() && !element.getText().isEmpty()) {
                System.out.println("Polling... element displayed with text: " + element.getText());
                return element;
            }
            return null;
        });

        Assert.assertNotNull(finishText);
        Assert.assertEquals(finishText.getText(), "Hello World!");

        System.out.println("\nFluent wait test PASSED\n");
    }

    // ================= FLUENT WAIT + EXPECTED CONDITIONS =================
    @Test
    public void demonstrateFluentWaitWithExpectedConditions() {
        System.out.println("\n=== FLUENT WAIT WITH EXPECTED CONDITIONS ===");

        driver.get("https://the-internet.herokuapp.com/dynamic_loading/2");
        driver.findElement(By.cssSelector("#start button")).click();

        Wait<WebDriver> fluentWait = new FluentWait<>(driver)
                .withTimeout(Duration.ofSeconds(10))
                .pollingEvery(Duration.ofMillis(300))
                .ignoring(NoSuchElementException.class);

        WebElement element = fluentWait.until(
                ExpectedConditions.visibilityOfElementLocated(By.id("finish"))
        );

        System.out.println("Element found: " + element.getText());
        Assert.assertEquals(element.getText(), "Hello World!");

        System.out.println("\nFluent + ExpectedConditions test PASSED\n");
    }

    // ================= COMPARISON =================
    @Test
    public void compareWaitStrategies() {
        System.out.println("\n=== COMPARING WAIT STRATEGIES ===");

        System.out.println("\n1. IMPLICIT WAIT");
        System.out.println("Pros : Simple, global");
        System.out.println("Cons : Less flexible, slows negative tests");
        System.out.println("Warning : Waits for presence only");

        System.out.println("\n2. EXPLICIT WAIT");
        System.out.println("Pros : Flexible, specific conditions");
        System.out.println("Recommended for most cases");

        System.out.println("\n3. FLUENT WAIT");
        System.out.println("Pros : Custom polling & exceptions");
        System.out.println("Use for advanced scenarios only");

        System.out.println("\nBEST PRACTICE:");
        System.out.println("Use WebDriverWait + ExpectedConditions (90% cases)");
        System.out.println("\nCompleted\n");
    }

    // ================= TEARDOWN =================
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
