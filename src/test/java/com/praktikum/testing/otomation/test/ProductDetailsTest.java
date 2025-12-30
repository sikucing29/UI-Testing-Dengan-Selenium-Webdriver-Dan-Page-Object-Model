package com.praktikum.testing.otomation.test;

import com.aventstack.extentreports.Status;
import com.praktikum.testing.otomation.pages.CartPage;
import com.praktikum.testing.otomation.pages.HomePage;
import com.praktikum.testing.otomation.pages.ProductPage;
import com.praktikum.testing.otomation.utils.ScreenshotUtil;
import org.testng.Assert;
import org.testng.annotations.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.Alert;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.Cookie;
import org.openqa.selenium.JavascriptExecutor;
import org.testng.SkipException;


import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.time.Duration;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;

// kalau ScreenshotUtil memang ada di project
// import utils.ScreenshotUtil;


/**
 * Test class untuk feature Product Details
 * Total: 5 test cases
 */
public class ProductDetailsTest extends BaseTest {

    @Test(priority = 1, description = "Test view product details")
    public void testViewProductDetails() {
        test.log(Status.INFO, "Memulai test view product details");

        HomePage homePage = new HomePage(driver);
        ProductPage productPage = new ProductPage(driver);

        homePage.goToHomePage();
        test.log(Status.INFO, "Buka halaman home");

        // Klik produk pertama
        homePage.clickProduct(0);
        test.log(Status.INFO, "Klik produk pertama");

        // Verifikasi detail produk
        String productName = productPage.getName();
        Assert.assertFalse(productName.isEmpty(), "Nama produk harus ditampilkan");

        test.log(Status.PASS, "Product details berhasil dibuka: " + productName);
    }

    @Test(priority = 2, description = "Test product image display")
    public void testProductImageDisplay() {
        test.log(Status.INFO, "Memulai test product image display");

        HomePage homePage = new HomePage(driver);
        ProductPage productPage = new ProductPage(driver);

        homePage.goToHomePage();
        test.log(Status.INFO, "Buka halaman home");

        homePage.clickProduct(0);
        test.log(Status.INFO, "Klik produk pertama");

        boolean imageDisplayed = productPage.isImageDisplayed();
        Assert.assertTrue(imageDisplayed, "Gambar produk harus ditampilkan");

        test.log(Status.PASS, "Gambar produk berhasil ditampilkan");
    }

    @Test(priority = 3, description = "Test product price display")
    public void testProductPriceDisplay() {
        test.log(Status.INFO, "Memulai test product price display");

        HomePage homePage = new HomePage(driver);
        ProductPage productPage = new ProductPage(driver);

        homePage.goToHomePage();
        test.log(Status.INFO, "Buka halaman home");

        homePage.clickProduct(0);
        test.log(Status.INFO, "Klik produk pertama");

        String price = productPage.getPrice();
        Assert.assertFalse(price.isEmpty(), "Harga produk harus ditampilkan");
        Assert.assertTrue(
                price.contains("$") || price.matches(".*\\d+.*"),
                "Harga harus mengandung angka atau simbol mata uang"
        );

        test.log(Status.PASS, "Harga produk berhasil ditampilkan: " + price);
    }

    @Test(priority = 4, description = "Test product description")
    public void testProductDescription() {
        test.log(Status.INFO, "Memulai test product description");

        HomePage homePage = new HomePage(driver);
        ProductPage productPage = new ProductPage(driver);

        homePage.goToHomePage();
        test.log(Status.INFO, "Buka halaman home");

        homePage.clickProduct(0);
        test.log(Status.INFO, "Klik produk pertama");

        String description = productPage.getDescription();

        // Tidak semua produk punya deskripsi
        test.log(Status.INFO,
                "Product description: " +
                        (description.isEmpty() ? "Tidak ada deskripsi" : description)
        );

        test.log(Status.PASS, "Test deskripsi produk selesai");
    }

    @Test(priority = 5, description = "Test add to cart dari details page - FAST")
    public void testAddToCartFromDetailsPage() {
        test.log(Status.INFO, "Memulai test add to cart dari details page - FAST VERSION");

        HomePage homePage = new HomePage(driver);
        ProductPage productPage = new ProductPage(driver);
        CartPage cartPage = new CartPage(driver);

        // 1. Langsung ke halaman home
        driver.get("http://demowebshop.tricentis.com/");
        test.log(Status.INFO, "Buka halaman home");

        // 2. Cari produk yang bukan Gift Card terlebih dahulu
        int productIndex = -1;

        try {
            // Coba cari produk non-Gift Card dengan cepat
            List<WebElement> productTitles = driver.findElements(By.cssSelector(".product-title a"));
            for (int i = 0; i < Math.min(5, productTitles.size()); i++) {
                String title = productTitles.get(i).getText().toLowerCase();
                if (!title.contains("gift card")) {
                    productIndex = i;
                    break;
                }
            }
        } catch (Exception e) {
            productIndex = 0; // Fallback
        }

        if (productIndex == -1) {
            // Jika semua Gift Card, pilih yang pertama
            productIndex = 0;
            test.log(Status.INFO, "Hanya ada Gift Card, gunakan yang pertama");
        }

        // 3. Klik produk
        driver.findElements(By.cssSelector(".product-title a")).get(productIndex).click();
        test.log(Status.INFO, "Klik produk index " + productIndex);

        // 4. Cek cepat apakah ini Gift Card
        boolean isGiftCard = false;
        try {
            // Cek cepat dengan melihat apakah ada form recipient
            List<WebElement> recipientFields = driver.findElements(
                    By.xpath("//*[contains(text(), 'Recipient') or contains(text(), 'recipient')]")
            );
            isGiftCard = !recipientFields.isEmpty();
        } catch (Exception e) {
            // Tidak perlu handle, anggap bukan Gift Card
        }

        // 5. Jika Gift Card, isi form dengan cepat dan langsung add to cart
        if (isGiftCard) {
            test.log(Status.INFO, "Produk adalah Gift Card, mengisi form dengan cepat...");

            // Isi form dengan cara langsung (tanpa wait)
            try {
                // Method 1: Coba isi semua input text yang ditemukan
                List<WebElement> textInputs = driver.findElements(By.cssSelector("input[type='text'], input[type='email']"));
                List<WebElement> textareas = driver.findElements(By.tagName("textarea"));

                // Isi dengan data test sederhana
                for (int i = 0; i < Math.min(4, textInputs.size()); i++) {
                    textInputs.get(i).sendKeys("test" + (i + 1) + "@test.com");
                }

                // Isi textarea jika ada
                if (!textareas.isEmpty()) {
                    textareas.get(0).sendKeys("Test message");
                }

                test.log(Status.INFO, "Form Gift Card diisi");

            } catch (Exception e) {
                test.log(Status.INFO, "Gagal mengisi form: " + e.getMessage());
                // Lanjutkan saja, mungkin website tidak butuh form diisi
            }

            // TUNGGU SEBENTAR SAJA (500ms) untuk memastikan form terisi
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        // 6. LANGSUNG KLIK ADD TO CART tanpa wait lama!
        try {
            WebElement addToCartBtn = driver.findElement(By.cssSelector(
                    "#add-to-cart-button, input[value='Add to cart'], button[type='submit'][value='Add to cart']"
            ));
            addToCartBtn.click();
            test.log(Status.INFO, "KLIK ADD TO CART!");
        } catch (Exception e) {
            // Coba locator lain
            try {
                driver.findElement(By.xpath("//input[@value='Add to cart']")).click();
            } catch (Exception ex) {
                test.log(Status.FAIL, "Tombol Add to Cart tidak ditemukan");
                Assert.fail("Tombol Add to Cart tidak ditemukan");
            }
        }

        // 7. Verifikasi cepat (max 3 detik)
        long startTime = System.currentTimeMillis();
        boolean addedToCart = false;

        while (System.currentTimeMillis() - startTime < 3000) {
            try {
                // Cek pesan sukses atau notifikasi
                List<WebElement> successMessages = driver.findElements(
                        By.xpath("//*[contains(text(), 'added to cart') or contains(text(), 'successfully added')]")
                );

                for (WebElement msg : successMessages) {
                    if (msg.isDisplayed()) {
                        addedToCart = true;
                        test.log(Status.INFO, "Pesan sukses: " + msg.getText());
                        break;
                    }
                }

                if (addedToCart) break;

                // Cek juga di cart quantity
                try {
                    WebElement cartQty = driver.findElement(By.cssSelector(".cart-qty"));
                    if (!cartQty.getText().equals("(0)")) {
                        addedToCart = true;
                        test.log(Status.INFO, "Cart quantity berubah: " + cartQty.getText());
                        break;
                    }
                } catch (Exception e) {
                    // Ignore
                }

                // Tunggu sebentar
                Thread.sleep(100);

            } catch (Exception e) {
                // Continue
            }
        }

        // 8. Assertion
        if (addedToCart) {
            test.log(Status.PASS, "Produk berhasil ditambahkan ke cart");
            Assert.assertTrue(true);
        } else {
            // Mungkin ada error message
            try {
                WebElement error = driver.findElement(By.cssSelector(".message-error, .error"));
                test.log(Status.FAIL, "Error: " + error.getText());
            } catch (Exception e) {
                test.log(Status.FAIL, "Tidak ada konfirmasi sukses atau error");
            }
            Assert.fail("Produk gagal ditambahkan ke cart");
        }

        // 9. Cleanup cepat
        try {
            driver.get("http://demowebshop.tricentis.com/cart");
            List<WebElement> removeCheckboxes = driver.findElements(By.name("removefromcart"));
            if (!removeCheckboxes.isEmpty()) {
                removeCheckboxes.get(0).click();
                driver.findElement(By.name("updatecart")).click();
                test.log(Status.INFO, "Cleanup: item dihapus dari cart");
            }
        } catch (Exception e) {
            // Skip cleanup jika gagal
        }
    }

    private int findNonGiftCardProduct() {
        try {
            List<WebElement> products = driver.findElements(By.cssSelector(".product-item, .item-box"));

            for (int i = 0; i < products.size(); i++) {
                try {
                    String title = products.get(i).findElement(By.cssSelector(".product-title, h2 a, h3 a"))
                            .getText().toLowerCase();

                    // Hindari Gift Card dan produk kompleks lainnya
                    if (!title.contains("gift card") &&
                            !title.contains("giftcard") &&
                            !title.contains("computer") &&
                            !title.contains("laptop") &&
                            !title.contains("desktop")) {
                        return i;
                    }
                } catch (Exception e) {
                    continue;
                }
            }

            return -1;

        } catch (Exception e) {
            return 0;
        }
    }

    /** Cek apakah produk saat ini adalah Gift Card */
    private boolean isGiftCardProduct() {
        try {
            // Cek berdasarkan beberapa indikator:
            // 1. Judul produk mengandung "Gift Card"
            String productTitle = driver.getTitle().toLowerCase();
            if (productTitle.contains("gift card")) {
                return true;
            }

            // 2. Ada form khusus untuk Gift Card
            List<WebElement> giftCardFields = driver.findElements(
                    By.xpath("//label[contains(text(), 'Recipient') or contains(text(), 'Sender')]")
            );
            if (!giftCardFields.isEmpty()) {
                return true;
            }

            // 3. Ada elemen dengan ID yang khusus Gift Card
            List<WebElement> giftCardInputs = driver.findElements(
                    By.cssSelector("[id*='giftcard'], [name*='giftcard']")
            );
            if (!giftCardInputs.isEmpty()) {
                return true;
            }

            return false;

        } catch (Exception e) {
            return false;
        }
    }

    /** Isi form untuk Gift Card */
    private void fillGiftCardForm(String recipientName, String recipientEmail,
                                  String senderName, String senderEmail, String message) {
        try {
            // Cari dan isi semua field Gift Card
            fillFieldIfExists("Recipient's Name", recipientName);
            fillFieldIfExists("Recipient's Email", recipientEmail);
            fillFieldIfExists("Your Name", senderName);
            fillFieldIfExists("Your Email", senderEmail);
            fillFieldIfExists("Message", message);

        } catch (Exception e) {
            System.out.println("Error filling gift card form: " + e.getMessage());
        }
    }

    /** Helper method untuk mengisi field berdasarkan label */
    private void fillFieldIfExists(String labelText, String value) {
        try {
            // Cari field berdasarkan label
            WebElement label = driver.findElement(
                    By.xpath("//label[contains(text(), '" + labelText + "')]")
            );

            // Cari input field yang terkait dengan label
            String forAttribute = label.getAttribute("for");
            if (forAttribute != null && !forAttribute.isEmpty()) {
                WebElement input = driver.findElement(By.id(forAttribute));
                input.clear();
                input.sendKeys(value);
            } else {
                // Coba cari input di sebelah label
                WebElement input = label.findElement(By.xpath("./following-sibling::input"));
                input.clear();
                input.sendKeys(value);
            }

        } catch (Exception e) {
            System.out.println("Field not found for label: " + labelText);
        }
    }
}
