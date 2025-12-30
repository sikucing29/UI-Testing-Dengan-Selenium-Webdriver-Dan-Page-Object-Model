package com.praktikum.testing.otomation.test.demo;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;

public class AlertHandlingDemo {

    private WebDriver driver;
    private WebDriverWait wait;

    // ================= SETUP =================
    @BeforeMethod
    public void setUp() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    // ================= SIMPLE ALERT =================
    @Test
    public void demonstrateSimpleAlert() {
        System.out.println("\n=== SIMPLE ALERT DEMO ===");

        driver.get("https://the-internet.herokuapp.com/javascript_alerts");

        driver.findElement(By.xpath("//button[text()='Click for JS Alert']")).click();
        System.out.println("Clicked JS Alert button");

        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        System.out.println("Alert appeared");

        String alertText = alert.getText();
        System.out.println("Alert text: " + alertText);
        Assert.assertEquals(alertText, "I am a JS Alert");

        alert.accept();
        System.out.println("Alert accepted");

        String result = driver.findElement(By.id("result")).getText();
        System.out.println("Result: " + result);
        Assert.assertEquals(result, "You successfully clicked an alert");

        System.out.println("\nSimple alert test PASSED\n");
    }

    // ================= CONFIRM ALERT =================
    @Test
    public void demonstrateConfirmAlert() {
        System.out.println("\n=== CONFIRM ALERT DEMO ===");

        driver.get("https://the-internet.herokuapp.com/javascript_alerts");

        // ACCEPT
        System.out.println("\nTest 1: Accept Confirm");
        driver.findElement(By.xpath("//button[text()='Click for JS Confirm']")).click();

        Alert confirmAlert = wait.until(ExpectedConditions.alertIsPresent());
        System.out.println("Confirm alert text: " + confirmAlert.getText());

        confirmAlert.accept();

        String acceptResult = driver.findElement(By.id("result")).getText();
        System.out.println("Result after Accept: " + acceptResult);
        Assert.assertEquals(acceptResult, "You clicked: Ok");

        // DISMISS
        System.out.println("\nTest 2: Dismiss Confirm");
        driver.findElement(By.xpath("//button[text()='Click for JS Confirm']")).click();

        Alert confirmAlert2 = wait.until(ExpectedConditions.alertIsPresent());
        confirmAlert2.dismiss();

        String dismissResult = driver.findElement(By.id("result")).getText();
        System.out.println("Result after Dismiss: " + dismissResult);
        Assert.assertEquals(dismissResult, "You clicked: Cancel");

        System.out.println("\nConfirm alert test PASSED\n");
    }

    // ================= PROMPT ALERT =================
    @Test
    public void demonstratePromptAlert() {
        System.out.println("\n=== PROMPT ALERT DEMO ===");

        driver.get("https://the-internet.herokuapp.com/javascript_alerts");

        driver.findElement(By.xpath("//button[text()='Click for JS Prompt']")).click();
        System.out.println("Clicked JS Prompt button");

        Alert promptAlert = wait.until(ExpectedConditions.alertIsPresent());
        System.out.println("Prompt alert text: " + promptAlert.getText());

        String inputText = "Selenium WebDriver Test";
        promptAlert.sendKeys(inputText);
        System.out.println("Entered text: " + inputText);

        promptAlert.accept();
        System.out.println("Prompt accepted");

        String result = driver.findElement(By.id("result")).getText();
        System.out.println("Result: " + result);
        Assert.assertEquals(result, "You entered: " + inputText);

        System.out.println("\nPrompt alert test PASSED\n");
    }

    // ================= ALERT METHODS =================
    @Test
    public void demonstrateAlertMethods() {
        System.out.println("\n=== ALL ALERT METHODS ===");

        driver.get("https://the-internet.herokuapp.com/javascript_alerts");

        driver.findElement(By.xpath("//button[text()='Click for JS Alert']")).click();

        Alert alert = wait.until(ExpectedConditions.alertIsPresent());

        System.out.println("\nAvailable Alert Methods:");
        System.out.println("1. getText()  -> " + alert.getText());
        System.out.println("2. accept()  -> Click OK");
        System.out.println("3. dismiss() -> Click Cancel (confirm/prompt)");
        System.out.println("4. sendKeys(text) -> Input text (prompt only)");

        alert.accept();

        System.out.println("\nAlert methods demo PASSED\n");
    }

    // ================= TEARDOWN =================
    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            try {
                Thread.sleep(1500);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            driver.quit();
        }
    }
}
