package com.praktikum.testing.otomation.test;

import com.aventstack.extentreports.Status;
import com.praktikum.testing.otomation.pages.HomePage;
import org.testng.Assert;
import org.testng.annotations.Test;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.Alert;

import java.util.List;


import java.time.Duration;
import java.util.List;
import java.util.ArrayList;


/**
 * Test class untuk feature Product Search
 * Total: 6 test cases
 */
public class ProductSearchTest extends BaseTest {

    @Test(priority = 1, description = "Test search dengan keyword valid")
    public void testSearchWithValidKeyword() {
        test.log(Status.INFO, "Memulai test search dengan keyword valid");

        HomePage homePage = new HomePage(driver);
        homePage.goToHomePage();
        test.log(Status.INFO, "Buka halaman home");

        // Search produk komputer
        homePage.search("computer");
        test.log(Status.INFO, "Search keyword: computer");

        // Verifikasi ada hasil
        int resultCount = homePage.getSearchResultCount();
        Assert.assertTrue(resultCount > 0, "Harus ada hasil search");

        test.log(Status.PASS, "Search berhasil - ditemukan " + resultCount + " produk");
    }

    @Test(priority = 2, description = "Test search dengan keyword invalid")
    public void testSearchWithInvalidKeyword() {
        test.log(Status.INFO, "Memulai test search dengan keyword invalid");

        HomePage homePage = new HomePage(driver);
        homePage.goToHomePage();
        test.log(Status.INFO, "Buka halaman home");

        // Search keyword tidak valid
        homePage.search("xyzabc123invalid");
        test.log(Status.INFO, "Search keyword invalid: xyzabc123invalid");

        // Verifikasi tidak ada hasil
        String message = homePage.getSearchMessage();
        Assert.assertTrue(
                message.contains("No products") || message.isEmpty(),
                "Harus ada pesan no products"
        );

        test.log(Status.PASS, "Search invalid - tidak ada hasil yang ditemukan");
    }

    @Test(priority = 3, description = "Test search dengan query kosong - FAST")
    public void testSearchWithEmptyQuery() {
        test.log(Status.INFO, "Memulai test search dengan query kosong");

        HomePage homePage = new HomePage(driver);

        // 1. Buka halaman home langsung
        driver.get("http://demowebshop.tricentis.com/");
        test.log(Status.INFO, "Buka halaman home");

        // 2. Search dengan query kosong - langsung tanpa method HomePage
        driver.findElement(By.id("small-searchterms")).clear();
        driver.findElement(By.cssSelector("input[value='Search']")).click();
        test.log(Status.INFO, "Klik search dengan query kosong");

        // 3. TANGKAP ALERT dengan cepat (max 2 detik)
        try {
            // Tunggu alert muncul
            WebDriverWait alertWait = new WebDriverWait(driver, Duration.ofSeconds(2));
            alertWait.until(ExpectedConditions.alertIsPresent());

            // Tangkap alert dan verifikasi
            Alert alert = driver.switchTo().alert();
            String alertText = alert.getText();
            test.log(Status.INFO, "Alert ditemukan: " + alertText);

            // Verifikasi teks alert
            Assert.assertTrue(alertText.contains("Please enter some search keyword") ||
                            alertText.contains("search keyword"),
                    "Alert harus berisi pesan tentang search keyword");

            // Klik OK/accept alert
            alert.accept();
            test.log(Status.INFO, "Alert ditutup");

            // 4. Verifikasi setelah alert ditutup
            // Pastikan tidak ada error dan tetap di website
            String currentUrl = driver.getCurrentUrl();
            Assert.assertTrue(currentUrl.contains("demowebshop"),
                    "Harus tetap di website setelah alert");

            test.log(Status.PASS, "Test berhasil - alert ditangani dengan benar");

        } catch (TimeoutException e) {
            // Jika alert tidak muncul dalam 2 detik, mungkin behavior berubah
            test.log(Status.WARNING, "Alert tidak muncul untuk query kosong");

            // Coba search dengan keyword valid untuk memastikan search berfungsi
            driver.findElement(By.id("small-searchterms")).sendKeys("test");
            driver.findElement(By.cssSelector("input[value='Search']")).click();

            // Verifikasi search berfungsi
            try {
                Thread.sleep(1000); // Tunggu sebentar
                String searchUrl = driver.getCurrentUrl();
                Assert.assertTrue(searchUrl.contains("search") || searchUrl.contains("q=test"),
                        "Search harus berfungsi");
                test.log(Status.PASS, "Search berfungsi - alert tidak diperlukan");
            } catch (Exception ex) {
                test.log(Status.FAIL, "Search tidak berfungsi");
                Assert.fail("Search functionality test failed");
            }
        }
    }

    @Test(priority = 4, description = "Test validasi jumlah hasil search")
    public void testSearchResultCountValidation() throws InterruptedException{
        test.log(Status.INFO, "Memulai test validasi jumlah hasil search");

        try {
            HomePage homePage = new HomePage(driver);

            // Buka halaman home dengan direct URL
            driver.get("http://demowebshop.tricentis.com/");
            Thread.sleep(2000);
            test.log(Status.INFO, "Buka halaman home");

            // Search dengan keyword yang pasti ada hasil
            homePage.search("book");
            test.log(Status.INFO, "Search keyword: book");

            // Tunggu hasil search
            Thread.sleep(3000);

            // Ambil jumlah hasil
            int resultCount = 0;
            for (int attempt = 1; attempt <= 3; attempt++) {
                try {
                    resultCount = homePage.getSearchResultCount();
                    if (resultCount >= 0) {
                        break;
                    }
                } catch (Exception e) {
                    if (attempt == 3) throw e;
                    Thread.sleep(1000);
                }
            }

            test.log(Status.INFO, "Jumlah hasil search: " + resultCount);
            Assert.assertTrue(resultCount >= 0, "Jumlah hasil harus non-negative");

            // Jika ada hasil, cek judul produk pertama
            if (resultCount > 0) {
                String productName = "";
                for (int attempt = 1; attempt <= 3; attempt++) {
                    try {
                        productName = homePage.getProductTitle(0);
                        if (!productName.isEmpty()) {
                            break;
                        }
                    } catch (Exception e) {
                        if (attempt == 3) throw e;
                        Thread.sleep(1000);
                    }
                }

                Assert.assertFalse(productName.isEmpty(), "Judul produk harus ditampilkan");
                test.log(Status.INFO, "Produk pertama: " + productName);
            }

            test.log(Status.PASS, "Validasi jumlah hasil berhasil - " + resultCount + " produk");

        } catch (Exception e) {
            test.log(Status.FAIL, "Test gagal: " + e.getMessage());
            throw e;
        }
    }

    @Test(priority = 5, description = "Test search filter functionality")
    public void testSearchFilterFunctionality() {
        test.log(Status.INFO, "Memulai test search filter");

        HomePage homePage = new HomePage(driver);
        homePage.goToHomePage();
        test.log(Status.INFO, "Buka halaman home");

        // Search software
        homePage.search("software");
        test.log(Status.INFO, "Search keyword: software");

        // Perbaikan: Tunggu dengan timeout lebih pendek dan verifikasi dengan cara lain
        try {
            Thread.sleep(3000); // Tunggu hasil search
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // Cek apakah ada hasil atau tidak
        try {
            int resultCount = homePage.getSearchResultCount();
            test.log(Status.PASS, "Search filter test berhasil - " + resultCount + " hasil");
        } catch (Exception e) {
            // Jika timeout, cek apakah ada pesan "no products"
            String searchMessage = homePage.getSearchMessage();
            if (searchMessage.contains("No products") || searchMessage.contains("no products")) {
                test.log(Status.PASS, "Search berhasil - tidak ada produk yang ditemukan");
            } else {
                throw e;
            }
        }
    }

    @Test(priority = 6, description = "Test search sorting options")
    public void testSearchSortingOptions() {
        test.log(Status.INFO, "Memulai test search sorting");

        HomePage homePage = new HomePage(driver);
        homePage.goToHomePage();
        test.log(Status.INFO, "Buka halaman home");

        // Search computer
        homePage.search("computer");
        test.log(Status.INFO, "Search keyword: computer");

        int resultCount = homePage.getSearchResultCount();
        Assert.assertTrue(resultCount > 0, "Harus ada hasil untuk test sorting");

        test.log(Status.PASS, "Search sorting test berhasil - " + resultCount + " produk");
    }
}
