package com.praktikum.testing.otomation.test;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.praktikum.testing.otomation.pages.HomePage;
import com.praktikum.testing.otomation.pages.LoginPage;
import com.praktikum.testing.otomation.pages.CartPage;
import com.praktikum.testing.otomation.utils.ExtentReportManager;
import com.praktikum.testing.otomation.utils.ScreenshotUtil;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.ITestResult;
import org.testng.annotations.*;

import java.lang.reflect.Method;
import java.time.Duration;

public class BaseTest {

    protected WebDriver driver;
    protected static ExtentReports extent;
    protected ExtentTest test;

    // ================= BEFORE SUITE =================
    @BeforeSuite
    public void setUpSuite() {
        extent = ExtentReportManager.getInstance();
        System.out.println("\n=== TEST SUITE STARTED ===\n");
    }

    // ================= BEFORE METHOD =================
    @BeforeMethod
    public void setUp(Method method) {

        // Setup WebDriver
        WebDriverManager.chromedriver().setup();
        driver = new ChromeDriver();
        driver.manage().window().maximize();

        // Create Extent test
        test = extent.createTest(method.getName());
        test.log(Status.INFO, "Test started: " + method.getName());
        test.log(Status.INFO, "Browser launched: Chrome");
    }

    // ================= AFTER METHOD =================
    @AfterMethod
    public void tearDown(ITestResult result) {

        if (result.getStatus() == ITestResult.FAILURE) {

            test.log(Status.FAIL, "Test Failed");
            test.log(Status.FAIL, result.getThrowable());

            String screenshotPath = ScreenshotUtil.captureScreenshot(
                    driver,
                    result.getMethod().getMethodName() + "_FAILED"
            );

            if (screenshotPath != null) {
                test.addScreenCaptureFromPath(screenshotPath);
            }

        } else if (result.getStatus() == ITestResult.SKIP) {

            test.log(Status.SKIP, "Test Skipped");
            test.log(Status.SKIP, result.getThrowable());

        } else {

            test.log(Status.PASS, "Test Passed");
        }

        // Quit browser
        if (driver != null) {
            driver.quit();
            test.log(Status.INFO, "Browser closed");
        }
    }

    // ================= AFTER SUITE =================
    @AfterSuite
    public void tearDownSuite() {
        if (extent != null) {
            extent.flush();
            System.out.println("\n=== TEST SUITE COMPLETED ===");
            System.out.println("Report generated: test-output/ExtentReport.html\n");
        }
    }
    // Di BaseTest.java, tambahkan method helper
    protected void clearCart() {
        try {
            CartPage cartPage = new CartPage(driver);
            cartPage.goToCartPage();
            if (!cartPage.isEmpty()) {
                // Hapus semua item
                while (cartPage.getItemCount() > 0) {
                    cartPage.removeItem(0);
                }
            }
        } catch (Exception e) {
            // Ignore errors
        }
    }

    protected void loginIfNeeded(String email, String password) {
        try {
            LoginPage loginPage = new LoginPage(driver);
            HomePage homePage = new HomePage(driver);

            if (!homePage.isUserLoggedIn()) {
                loginPage.goToLoginPage();
                loginPage.login(email, password);
                Thread.sleep(2000);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Contoh pattern untuk handle element yang mungkin lambat
    protected boolean waitForElement(By locator, int timeoutSeconds) {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));
            wait.until(ExpectedConditions.presenceOfElementLocated(locator));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }
}
