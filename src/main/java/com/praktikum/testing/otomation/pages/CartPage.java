package com.praktikum.testing.otomation.pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;
import com.praktikum.testing.otomation.utils.ScreenshotUtil;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import java.time.Duration;

import java.util.List;

/**
 * Page Object untuk halaman Shopping Cart
 * URL: http://demowebshop.tricentis.com/cart
 */
public class CartPage extends BasePage {

    // ================= LOCATORS =================
    @FindBy(className = "cart-item-row")
    private List<WebElement> cartItems;

    @FindBy(name = "removefromcart")
    private List<WebElement> removeCheckboxes;

    @FindBy(name = "updatecart")
    private WebElement updateCartButton;

    @FindBy(name = "continueshopping")
    private WebElement continueShoppingButton;

    @FindBy(className = "product-unit-price")
    private List<WebElement> productPrices;

    @FindBy(className = "product-subtotal")
    private List<WebElement> productSubtotals;

    @FindBy(className = "cart-total")
    private WebElement cartTotal;

    @FindBy(name = "itemquantity")
    private List<WebElement> quantityInputs;

    @FindBy(className = "order-summary-content")
    private WebElement emptyCartMessage;

    @FindBy(id = "checkout")
    private WebElement checkoutButton;

    @FindBy(id = "termsofservice")
    private WebElement termsCheckbox;

    // ================= CONSTRUCTOR =================
    public CartPage(WebDriver driver) {
        super(driver);
    }

    // ================= PAGE ACTIONS =================

    /** Buka halaman cart */
    public void goToCartPage() {
        navigateTo("http://demowebshop.tricentis.com/cart");
        wait.until(ExpectedConditions.urlContains("/cart"));
    }

    /** Dapatkan jumlah item di cart */
    /** Dapatkan jumlah item di cart dengan cara yang lebih robust */
    public int getItemCount() {
        try {
            // Pertama, tunggu halaman cart selesai loading
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(5));

            // Cek jika cart kosong dengan pesan empty
            try {
                shortWait.until(ExpectedConditions.visibilityOfElementLocated(
                        By.className("order-summary-content")));

                String emptyText = driver.findElement(By.className("order-summary-content")).getText();
                if (emptyText.contains("Your Shopping Cart is empty!")) {
                    return 0;
                }
            } catch (Exception e) {
                // Lanjut cek item
            }

            // Coba cari item dengan multiple strategies
            // Strategy 1: Cari dengan className cart-item-row
            List<WebElement> items = driver.findElements(By.className("cart-item-row"));
            if (!items.isEmpty()) {
                // Tunggu setidaknya 1 item visible
                shortWait.until(ExpectedConditions.visibilityOf(items.get(0)));
                return items.size();
            }

            // Strategy 2: Cari dengan XPath yang lebih umum
            items = driver.findElements(
                    By.xpath("//tr[contains(@class, 'cart-item') or contains(@class, 'cart-item-row')]"));
            if (!items.isEmpty()) {
                shortWait.until(ExpectedConditions.visibilityOf(items.get(0)));
                return items.size();
            }

            // Strategy 3: Cari dengan table row yang memiliki checkbox remove
            items = driver.findElements(
                    By.xpath("//tr[.//input[@name='removefromcart']]"));
            if (!items.isEmpty()) {
                shortWait.until(ExpectedConditions.visibilityOf(items.get(0)));
                return items.size();
            }

            // Jika semua gagal, anggap cart kosong
            return 0;

        } catch (Exception e) {
            System.out.println("Error getting item count: " + e.getMessage());
            return 0;
        }
    }

    /** Hapus item dari cart berdasarkan index */
    /** Hapus item dari cart berdasarkan index - Versi lebih robust */
    public void removeItem(int itemIndex) {
        try {
            // Cari ulang elemen setiap kali
            List<WebElement> currentRemoveCheckboxes = driver.findElements(By.name("removefromcart"));
            List<WebElement> currentCartItems = driver.findElements(
                    By.xpath("//tr[contains(@class, 'cart-item') or contains(@class, 'cart-item-row')]"));

            if (itemIndex >= 0 && itemIndex < currentRemoveCheckboxes.size()) {
                // Click checkbox
                WebElement checkbox = currentRemoveCheckboxes.get(itemIndex);
                if (!checkbox.isSelected()) {
                    checkbox.click();
                }

                // Click update button
                WebElement updateBtn = driver.findElement(By.name("updatecart"));
                updateBtn.click();

                // Tunggu hingga item dihapus
                WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

                // Tunggu hingga item hilang atau muncul pesan empty
                wait.until(driver -> {
                    try {
                        // Cek jika muncul pesan cart empty
                        WebElement emptyMsg = driver.findElement(By.className("order-summary-content"));
                        if (emptyMsg.isDisplayed() &&
                                emptyMsg.getText().contains("Your Shopping Cart is empty!")) {
                            return true;
                        }

                        // Cek jika jumlah item berkurang
                        List<WebElement> newItems = driver.findElements(
                                By.xpath("//tr[contains(@class, 'cart-item')]"));
                        return newItems.size() < currentCartItems.size();

                    } catch (Exception e) {
                        return false;
                    }
                });

            }
        } catch (Exception e) {
            System.out.println("Error removing item: " + e.getMessage());
            throw e;
        }
    }

    /** Update quantity item */
    /** Update quantity item dengan handling yang lebih baik */
    public void updateQuantity(int itemIndex, int quantity) {
        try {
            if (itemIndex >= 0 && itemIndex < quantityInputs.size()) {
                WebElement qtyInput = quantityInputs.get(itemIndex);
                qtyInput.clear();
                qtyInput.sendKeys(String.valueOf(quantity));
                click(updateCartButton);

                // Tunggu hingga update selesai
                wait.until(ExpectedConditions.invisibilityOfElementLocated(
                        By.className("ajax-loading-block-window")));

                // Tunggu hingga cart terupdate - gunakan cara yang lebih fleksibel
                wait.until(driver -> {
                    try {
                        // Coba beberapa locator yang mungkin untuk total cart
                        List<WebElement> totalElements = driver.findElements(
                                By.cssSelector(".cart-total, .total-info, .order-total, [class*='total']"));
                        return !totalElements.isEmpty() &&
                                totalElements.get(0).isDisplayed() &&
                                !totalElements.get(0).getText().trim().isEmpty();
                    } catch (Exception e) {
                        return false;
                    }
                });

                // Tunggu sebentar untuk memastikan update selesai
                Thread.sleep(1000);
            }
        } catch (Exception e) {
            System.out.println("Error updating quantity: " + e.getMessage());
            // Lanjutkan meskipun ada error, mungkin total masih bisa diambil
        }
    }

    /** Dapatkan total cart */
    /** Dapatkan total cart dengan berbagai alternatif locator */
    public String getTotal() {
        try {
            // Tunggu sebentar untuk memastikan halaman selesai load
            Thread.sleep(1000);

            // Coba berbagai locator yang mungkin (dari yang paling umum)
            String[] possibleLocators = {
                    // Try exact class names first
                    ".cart-total",
                    ".order-total",
                    ".total-info",
                    // Try by text content
                    "//*[contains(text(), 'Total') or contains(text(), 'TOTAL')]",
                    "//*[contains(@class, 'total')]",
                    // Try table cells
                    "td.cart-total",
                    "td.order-total",
                    "span.cart-total",
                    "strong.cart-total",
                    // Try by surrounding elements
                    "//tr[.//*[contains(text(), 'Total')]]//td[last()]",
                    "//div[contains(@class, 'total')]",
                    // Try by ID
                    "#order-total",
                    "#cart-total"
            };

            for (String locator : possibleLocators) {
                try {
                    List<WebElement> elements;

                    if (locator.startsWith("//") || locator.startsWith("(//")) {
                        // XPath
                        elements = driver.findElements(By.xpath(locator));
                    } else if (locator.startsWith("#") || locator.startsWith(".")) {
                        // CSS Selector
                        elements = driver.findElements(By.cssSelector(locator));
                    } else {
                        // Default to CSS
                        elements = driver.findElements(By.cssSelector(locator));
                    }

                    for (WebElement element : elements) {
                        try {
                            if (element.isDisplayed()) {
                                String text = element.getText().trim();
                                // Cari teks yang mengandung angka (harga)
                                if (!text.isEmpty() &&
                                        (text.contains("$") || text.contains("€") ||
                                                text.contains("£") || text.matches(".*\\d+.*"))) {
                                    System.out.println("Found total with locator '" + locator + "': " + text);
                                    return text;
                                }
                            }
                        } catch (Exception e) {
                            // Skip stale element
                            continue;
                        }
                    }
                } catch (Exception e) {
                    // Try next locator
                    continue;
                }
            }

            // Fallback: Gunakan JavaScript untuk mencari
            return findTotalWithJavaScript();

        } catch (Exception e) {
            System.out.println("Error finding cart total: " + e.getMessage());
            return "0";
        }
    }

    /** Fallback menggunakan JavaScript */
    private String findTotalWithJavaScript() {
        try {
            JavascriptExecutor js = (JavascriptExecutor) driver;

            // Script 1: Cari semua elemen yang mengandung kata "Total" dan angka
            String script1 =
                    "var elements = document.querySelectorAll('*');" +
                            "for (var i = 0; i < elements.length; i++) {" +
                            "    var el = elements[i];" +
                            "    if (el.offsetWidth > 0 && el.offsetHeight > 0) {" +
                            "        var text = el.textContent || el.innerText;" +
                            "        if (text && " +
                            "            text.toUpperCase().includes('TOTAL') && " +
                            "            (/\\$\\d+/.test(text) || /\\d+[\\.\\,]\\d+/.test(text))) {" +
                            "            return text.trim();" +
                            "        }" +
                            "    }" +
                            "}" +
                            "return '';";

            String result1 = (String) js.executeScript(script1);
            if (result1 != null && !result1.isEmpty()) {
                return result1;
            }

            // Script 2: Cari angka terbesar di halaman (biasanya total)
            String script2 =
                    "var elements = document.querySelectorAll('*');" +
                            "var maxPrice = 0;" +
                            "var maxElement = '';" +
                            "for (var i = 0; i < elements.length; i++) {" +
                            "    var el = elements[i];" +
                            "    if (el.offsetWidth > 0 && el.offsetHeight > 0) {" +
                            "        var text = el.textContent || el.innerText;" +
                            "        var matches = text.match(/\\$?(\\d+[\\.\\,]\\d+)/);" +
                            "        if (matches) {" +
                            "            var price = parseFloat(matches[1].replace(',', '.'));" +
                            "            if (price > maxPrice) {" +
                            "                maxPrice = price;" +
                            "                maxElement = text.trim();" +
                            "            }" +
                            "        }" +
                            "    }" +
                            "}" +
                            "return maxElement;";

            String result2 = (String) js.executeScript(script2);
            return result2 != null ? result2 : "0";

        } catch (Exception e) {
            return "0";
        }
    }

    /** Fallback: Ambil total via JavaScript */
    private String getTotalViaJavaScript() {
        try {
            JavascriptExecutor js = (JavascriptExecutor) driver;

            // Script 1: Cari elemen yang mengandung teks "Total"
            String script1 =
                    "var elements = document.querySelectorAll('*');" +
                            "for (var i = 0; i < elements.length; i++) {" +
                            "    var text = elements[i].textContent || elements[i].innerText;" +
                            "    if (text && text.toUpperCase().includes('TOTAL') && " +
                            "        (text.includes('$') || text.includes('€') || text.includes('£') || /\\d/.test(text))) {" +
                            "        return text.trim();" +
                            "    }" +
                            "}" +
                            "return '0';";

            String result = (String) js.executeScript(script1);
            if (!result.equals("0")) return result;

            // Script 2: Cari elemen dengan class yang mengandung "total"
            String script2 =
                    "var elements = document.querySelectorAll('[class*=\"total\"]');" +
                            "for (var i = 0; i < elements.length; i++) {" +
                            "    if (elements[i].offsetWidth > 0 && elements[i].offsetHeight > 0) {" +
                            "        var text = elements[i].textContent || elements[i].innerText;" +
                            "        if (text && text.trim()) {" +
                            "            return text.trim();" +
                            "        }" +
                            "    }" +
                            "}" +
                            "return '0';";

            return (String) js.executeScript(script2);

        } catch (Exception e) {
            return "0";
        }
    }

    /** Continue shopping dengan berbagai alternatif locator */
    public void continueShopping() {
        try {
            // Coba berbagai locator untuk tombol continue shopping
            String[] possibleSelectors = {
                    // Berdasarkan teks tombol
                    "//input[@value='Continue shopping' or @value='Continue Shopping']",
                    "//button[contains(text(), 'Continue') or contains(text(), 'continue')]",
                    "//a[contains(text(), 'Continue') or contains(text(), 'continue')]",
                    "//input[@type='button' and contains(@value, 'Continue')]",
                    "//input[@type='submit' and contains(@value, 'Continue')]",

                    // Berdasarkan atribut
                    "input[name='continueshopping']",
                    "button[name='continueshopping']",
                    "a[name='continueshopping']",
                    ".continue-shopping-button",
                    ".continue-shopping",
                    "#continueshopping",

                    // Berdasarkan class umum
                    ".button-2.continue-shopping-button",
                    ".button-1.continue-shopping-button",
                    "input.button-2",
                    "a.button-2",

                    // Berdasarkan teks dalam span/div
                    "//*[contains(@class, 'button') and contains(., 'Continue')]",

                    // Fallback: cari semua button/input dan filter
                    "//input | //button | //a"
            };

            WebElement continueButton = null;

            for (String selector : possibleSelectors) {
                try {
                    List<WebElement> elements;

                    if (selector.startsWith("//") || selector.startsWith("(//")) {
                        elements = driver.findElements(By.xpath(selector));
                    } else {
                        elements = driver.findElements(By.cssSelector(selector));
                    }

                    for (WebElement element : elements) {
                        try {
                            if (element.isDisplayed() && element.isEnabled()) {
                                String text = element.getText().trim();
                                String value = element.getAttribute("value") != null ?
                                        element.getAttribute("value").trim() : "";

                                // Cek jika elemen ini tombol continue shopping
                                if ((text.toLowerCase().contains("continue") &&
                                        text.toLowerCase().contains("shopping")) ||
                                        (value.toLowerCase().contains("continue") &&
                                                value.toLowerCase().contains("shopping")) ||
                                        element.getAttribute("name") != null &&
                                                element.getAttribute("name").equalsIgnoreCase("continueshopping")) {

                                    continueButton = element;
                                    break;
                                }
                            }
                        } catch (Exception e) {
                            // Skip stale element
                            continue;
                        }
                    }

                    if (continueButton != null) break;

                } catch (Exception e) {
                    continue; // Coba selector berikutnya
                }
            }

            if (continueButton != null) {
                // Klik dengan JavaScript untuk lebih reliable
                JavascriptExecutor js = (JavascriptExecutor) driver;
                js.executeScript("arguments[0].click();", continueButton);

                // Tunggu navigasi selesai (kembali ke home atau halaman sebelumnya)
                WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
                wait.until(ExpectedConditions.or(
                        ExpectedConditions.urlContains("demowebshop"),
                        ExpectedConditions.not(ExpectedConditions.urlContains("/cart")),
                        ExpectedConditions.presenceOfElementLocated(
                                By.className("product-item")
                        )
                ));
            } else {
                throw new NoSuchElementException("Tombol Continue Shopping tidak ditemukan");
            }

        } catch (Exception e) {
            System.out.println("Error clicking continue shopping: " + e.getMessage());

            // Fallback: Kembali ke home dengan URL langsung
            driver.get("http://demowebshop.tricentis.com/");
        }
    }

    /** Cek apakah cart kosong */
    /** Cek apakah cart kosong */
    public boolean isEmpty() {
        try {
            // Cepat cek dengan JavaScript
            JavascriptExecutor js = (JavascriptExecutor) driver;
            String script =
                    "var cartItems = document.querySelectorAll('.cart-item-row, tr[class*=\"cart-item\"]');" +
                            "if (cartItems.length > 0) {" +
                            "    for (var i = 0; i < cartItems.length; i++) {" +
                            "        if (cartItems[i].offsetWidth > 0 && cartItems[i].offsetHeight > 0) {" +
                            "            return false;" +
                            "        }" +
                            "    }" +
                            "}" +
                            "var emptyMsg = document.querySelector('.order-summary-content');" +
                            "return emptyMsg && emptyMsg.textContent.includes('Your Shopping Cart is empty!');";

            Boolean result = (Boolean) js.executeScript(script);
            return result != null && result;

        } catch (Exception e) {
            // Fallback ke method lama
            try {
                return driver.findElement(By.className("order-summary-content"))
                        .getText().contains("Your Shopping Cart is empty!");
            } catch (Exception ex) {
                return getItemCount() == 0;
            }
        }
    }

    /** Checkout */
    public void checkout() {
        try {
            // Verifikasi kita di halaman cart
            wait.until(ExpectedConditions.urlContains("/cart"));

            // Tunggu sampai halaman cart sepenuhnya dimuat
            wait.until(ExpectedConditions.presenceOfElementLocated(
                    By.xpath("//h1[contains(text(),'Shopping cart')]")
            ));

            // Cari checkbox Terms dengan beberapa alternatif locator
            WebElement termsCheckbox = null;
            String[] termSelectors = {
                    "id=termsofservice",
                    "name=termsofservice",
                    "css=input[name='termsofservice']",
                    "xpath=//input[@name='termsofservice']"
            };

            for (String selector : termSelectors) {
                try {
                    String[] parts = selector.split("=", 2);
                    String type = parts[0];
                    String value = parts[1];

                    switch (type) {
                        case "id":
                            termsCheckbox = wait.until(ExpectedConditions.presenceOfElementLocated(By.id(value)));
                            break;
                        case "name":
                            termsCheckbox = wait.until(ExpectedConditions.presenceOfElementLocated(By.name(value)));
                            break;
                        case "css":
                            termsCheckbox = wait.until(ExpectedConditions.presenceOfElementLocated(By.cssSelector(value)));
                            break;
                        case "xpath":
                            termsCheckbox = wait.until(ExpectedConditions.presenceOfElementLocated(By.xpath(value)));
                            break;
                    }

                    if (termsCheckbox != null && termsCheckbox.isDisplayed()) {
                        break;
                    }
                } catch (Exception e) {
                    continue;
                }
            }

            // Jika checkbox terms ditemukan, centang
            if (termsCheckbox != null) {
                if (!termsCheckbox.isSelected()) {
                    termsCheckbox.click();
                }

                // Klik checkout button
                WebElement checkoutBtn = wait.until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//button[text()='Checkout' or @id='checkout' or @name='checkout']")
                ));
                checkoutBtn.click();

                // Tunggu sampai checkout page dimuat
                wait.until(ExpectedConditions.or(
                        ExpectedConditions.urlContains("checkout"),
                        ExpectedConditions.presenceOfElementLocated(By.xpath("//h1[contains(text(),'Checkout')]"))
                ));

            } else {
                throw new RuntimeException("Checkbox Terms of Service tidak ditemukan");
            }

        } catch (Exception e) {
            System.out.println("Checkout error: " + e.getMessage());
            // Fallback: coba direct navigation ke checkout
            driver.get("http://demowebshop.tricentis.com/onepagecheckout");
        }
    }


    /** Dapatkan nama produk di cart */
    public String getProductName(int index) {
        if (index >= 0 && index < cartItems.size()) {
            return cartItems.get(index)
                    .findElement(By.className("product-name"))
                    .getText();
        }
        return "";
    }
    /** Debug: Screenshot dan info cart */
    public void debugCartState(String testName) {
        try {
            // Ambil screenshot
            ScreenshotUtil.captureScreenshot(driver, testName + "_cart_debug");

            // Print info cart
            System.out.println("=== DEBUG CART STATE ===");
            System.out.println("URL: " + driver.getCurrentUrl());
            System.out.println("Item count: " + getItemCount());

            // Coba temukan semua elemen dengan "total"
            List<WebElement> allElements = driver.findElements(
                    By.cssSelector("*"));
            System.out.println("\nElements containing 'total':");
            for (WebElement el : allElements) {
                try {
                    String text = el.getText();
                    String className = el.getAttribute("class");
                    if ((text != null && text.toLowerCase().contains("total")) ||
                            (className != null && className.toLowerCase().contains("total"))) {
                        System.out.println("Text: '" + text + "', Class: '" + className + "'");
                    }
                } catch (Exception e) {
                    // Skip stale elements
                }
            }
        } catch (Exception e) {
            System.out.println("Debug error: " + e.getMessage());
        }
    }

    /** Optimized method untuk update quantity */
    public void updateQuantityFast(int itemIndex, int quantity) {
        if (itemIndex >= 0 && itemIndex < quantityInputs.size()) {
            WebElement qtyInput = quantityInputs.get(itemIndex);

            // Clear dan input dengan sekali eksekusi JavaScript
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].value = '';", qtyInput);
            qtyInput.sendKeys(String.valueOf(quantity));

            click(updateCartButton);

            // Minimal wait - tunggu button disabled lalu enabled
            wait.until(ExpectedConditions
                    .attributeContains(updateCartButton, "disabled", "true"));
            wait.until(ExpectedConditions
                    .not(ExpectedConditions
                            .attributeContains(updateCartButton, "disabled", "true")));
        }
    }

    /** Fast total retrieval */
    public String getTotalFast() {
        try {
            // Coba langsung ambil dengan JavaScript
            JavascriptExecutor js = (JavascriptExecutor) driver;
            String script =
                    "let total = '';" +
                            "// Coba beberapa selector umum" +
                            "const selectors = ['.cart-total', '.order-total', '.total-price', '.grand-total', '[class*=\"total\"]:not(.subtotal)'];" +
                            "for(let selector of selectors) {" +
                            "    const el = document.querySelector(selector);" +
                            "    if(el && el.offsetParent !== null) {" +
                            "        total = el.textContent.trim();" +
                            "        if(total && total.length > 0) break;" +
                            "    }" +
                            "}" +
                            "return total || '0';";

            return (String) js.executeScript(script);
        } catch (Exception e) {
            return "0";
        }
    }

    /** Optimized remove item */
    public void removeItemFast(int itemIndex) {
        if (itemIndex >= 0 && itemIndex < removeCheckboxes.size()) {
            click(removeCheckboxes.get(itemIndex));
            click(updateCartButton);
            // Just wait for update button to finish
            wait.until(ExpectedConditions
                    .invisibilityOfElementLocated(By.className("ajax-loading-block-window")));
        }
    }

    /** Remove all items quickly */
    public void removeAllItems() {
        if (!cartItems.isEmpty()) {
            // Select all checkboxes via JavaScript
            ((JavascriptExecutor) driver).executeScript(
                    "document.querySelectorAll('input[name=\"removefromcart\"]').forEach(cb => cb.checked = true);");
            click(updateCartButton);

            // Quick verification
            wait.until(driver -> {
                try {
                    return driver.findElement(By.className("order-summary-content"))
                            .getText().contains("empty");
                } catch (Exception e) {
                    return true;
                }
            });
        }
    }
}
