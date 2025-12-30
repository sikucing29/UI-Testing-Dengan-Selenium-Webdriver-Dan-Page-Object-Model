package com.praktikum.testing.otomation.test.demo;

import com.praktikum.testing.otomation.utils.ScreenshotUtil;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.time.Duration;

public class JavaScriptExecutorDemo {

    private WebDriver driver;
    private JavascriptExecutor js;
    private WebDriverWait wait;

    @BeforeMethod
    public void setUp() {
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
        js = (JavascriptExecutor) driver;
        wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    @Test
    public void demonstrateJavaScriptExecution() {
        System.out.println("\n=== JAVASCRIPT EXECUTOR DEMO ===");

        driver.get("https://the-internet.herokuapp.com/login");

        // 1. Execute simple JavaScript
        System.out.println("\n1. Getting page title via JavaScript:");
        String title = (String) js.executeScript("return document.title;");
        System.out.println("Title: " + title);

        // 2. Scroll to element
        System.out.println("\n2. Scrolling to element:");
        WebElement footer = wait.until(ExpectedConditions
                .presenceOfElementLocated(By.cssSelector("#page-footer")));
        js.executeScript("arguments[0].scrollIntoView({behavior: 'smooth', block: 'center'});", footer);
        System.out.println("Scrolled to footer");

        pause(1000);

        // 3. Scroll to top
        System.out.println("\n3. Scrolling to top:");
        js.executeScript("window.scrollTo({top: 0, behavior: 'smooth'});");
        System.out.println("Scrolled to top");

        pause(1000);

        // 4. Highlight element
        System.out.println("\n4. Highlighting element:");
        WebElement usernameField = wait.until(ExpectedConditions
                .presenceOfElementLocated(By.id("username")));
        js.executeScript(
                "arguments[0].style.border='3px solid red';",
                usernameField
        );
        System.out.println("Username field highlighted");

        pause(1000);

        // 5. Click element using JavaScript
        System.out.println("\n5. Clicking via JavaScript:");
        WebElement loginButton = wait.until(ExpectedConditions
                .elementToBeClickable(By.cssSelector("button[type='submit']")));

        String innerHTMLBeforeClick = (String) js.executeScript(
                "return arguments[0].innerHTML;",
                loginButton
        );
        System.out.println("Button innerHTML before click: " + innerHTMLBeforeClick);

        js.executeScript("arguments[0].click();", loginButton);
        System.out.println("Login button clicked");

        // 6. Enter text using JavaScript
        System.out.println("\n6. Entering text via JavaScript:");
        wait.until(ExpectedConditions.presenceOfElementLocated(By.id("flash")));

        js.executeScript(
                "document.getElementById('username').value='testuser';"
        );
        System.out.println("Username entered via JS");

        // 7. Get element properties
        System.out.println("\n7. Getting element properties:");
        try {
            WebElement newLoginButton = wait.until(ExpectedConditions
                    .presenceOfElementLocated(By.cssSelector("button[type='submit']")));

            String innerHTMLAfter = (String) js.executeScript(
                    "return arguments[0].innerHTML;",
                    newLoginButton
            );
            System.out.println("Button innerHTML after click: " + innerHTMLAfter);
        } catch (Exception e) {
            System.out.println("Button not found after click (expected if page changed)");
        }

        // 8. Additional JavaScript examples
        System.out.println("\n8. Additional JavaScript Operations:");

        String currentUrl = (String) js.executeScript("return window.location.href;");
        System.out.println("Current URL: " + currentUrl);

        long viewportWidth = (Long) js.executeScript("return window.innerWidth;");
        long viewportHeight = (Long) js.executeScript("return window.innerHeight;");
        System.out.println("Viewport size: " + viewportWidth + " x " + viewportHeight);

        js.executeScript("document.title='Modified by Selenium';");
        String modifiedTitle = (String) js.executeScript("return document.title;");
        System.out.println("Modified title: " + modifiedTitle);

        System.out.println("\nJavaScript execution test PASSED\n");
    }

    @Test
    public void demonstrateAdvancedJavaScriptOperations() {
        System.out.println("\n=== ADVANCED JAVASCRIPT OPERATIONS ===");

        driver.get("https://the-internet.herokuapp.com/login");

        // 1. Create and add new element
        System.out.println("\n1. Creating new element via JavaScript:");
        js.executeScript(
                "var newDiv = document.createElement('div');" +
                        "newDiv.id='selenium-added-div';" +
                        "newDiv.innerHTML='<h3>Added by Selenium JavaScript</h3>';" +
                        "newDiv.style.backgroundColor='yellow';" +
                        "newDiv.style.padding='10px';" +
                        "newDiv.style.margin='10px';" +
                        "document.body.prepend(newDiv);"
        );
        System.out.println("Added new div element via JS");

        pause(1000);

        // 2. Remove element
        System.out.println("\n2. Removing element via JavaScript:");
        js.executeScript(
                "var element=document.querySelector('h2');" +
                        "if(element){element.remove();} else {console.log('No h2 element found');}"
        );
        System.out.println("Tried to remove h2 element via JS");

        pause(1000);

        // 3. Modify element styles
        System.out.println("\n3. Modifying styles via JavaScript:");
        js.executeScript(
                "var el=document.querySelector('.example');" +
                        "if(el){el.style.backgroundColor='lightblue';el.style.padding='20px';}" +
                        "else {console.log('.example not found');}"
        );
        System.out.println("Modified styles via JS");

        // 4. Execute async JavaScript
        System.out.println("\n4. Executing async JavaScript:");
        try {
            String result = (String) js.executeAsyncScript(
                    "var callback=arguments[arguments.length-1];" +
                            "setTimeout(function(){" +
                            "document.title='Async Title Change';" +
                            "callback('Async operation completed');" +
                            "},2000);"
            );
            System.out.println("Async JavaScript result: " + result);
        } catch (Exception e) {
            System.out.println("Async script failed: " + e.getMessage());
        }

        System.out.println("\nAdvanced JavaScript operations test PASSED\n");
    }

    @Test
    public void demonstrateScreenshotCapture() {
        System.out.println("\n=== SCREENSHOT CAPTURE DEMO ===");

        driver.get("https://the-internet.herokuapp.com/login");
        System.out.println("Navigated to login page");

        // Screenshot 1
        ScreenshotUtil.captureScreenshot(driver, "login_page_initial");

        // Fill form
        WebElement username = wait.until(ExpectedConditions
                .presenceOfElementLocated(By.id("username")));
        username.sendKeys("tomsmith");

        WebElement password = driver.findElement(By.id("password"));
        password.sendKeys("SuperSecretPassword!");

        // Screenshot 2
        ScreenshotUtil.captureScreenshot(driver, "login_page_filled");

        // Login
        WebElement loginBtn = driver.findElement(By.cssSelector("button[type='submit']"));
        loginBtn.click();

        try {
            wait.until(ExpectedConditions.urlContains("/secure"));

            // Screenshot 3
            ScreenshotUtil.captureScreenshot(driver, "secure_page_success");

            // JS modification + screenshot
            js.executeScript("document.body.style.backgroundColor='lightgreen';");
            pause(500);
            ScreenshotUtil.captureScreenshot(driver, "page_with_js_modifications");

            System.out.println("\nScreenshot test PASSED");
            System.out.println("Check folder: src/test/resources/screenshots/\n");
        } catch (Exception e) {
            ScreenshotUtil.captureScreenshot(driver, "login_failed");
            throw e;
        }
    }

    @AfterMethod
    public void tearDown() {
        if (driver != null) {
            pause(1000);
            driver.quit();
        }
    }

    private void pause(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}