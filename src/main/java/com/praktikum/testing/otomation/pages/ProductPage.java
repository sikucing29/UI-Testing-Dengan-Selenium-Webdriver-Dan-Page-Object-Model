package com.praktikum.testing.otomation.pages;

import com.praktikum.testing.otomation.utils.ScreenshotUtil;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.By;
import java.time.Duration;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;


/**
 * Page Object untuk halaman Detail Produk
 */
public class ProductPage extends BasePage {

    // ================= LOCzATORS =================

    @FindBy(className = "product-name")
    private WebElement productName;

    @FindBy(className = "product-price")
    private WebElement productPrice;

    @FindBy(className = "short-description")
    private WebElement productDescription;

    @FindBy(className = "picture")
    private WebElement productImage;

    @FindBy(id = "add-to-cart-button")
    private WebElement addToCartButton;

    @FindBy(id = "product_enteredQuantity")
    private WebElement quantityInput;

    @FindBy(className = "content")
    private WebElement notificationMessage;

    @FindBy(linkText = "shopping cart")
    private WebElement cartLink;

    @FindBy(css = "input[value='Add to cart'], button[type='submit'][value='Add to cart'], .add-to-cart-button")
    private List<WebElement> addToCartButtons;

    @FindBy(className = "add-to-cart")
    private WebElement addToCartSection;


    // ================= CONSTRUCTOR =================

    public ProductPage(WebDriver driver) {
        super(driver);
    }

    // ================= PAGE DATA =================

    /** Ambil nama produk */
    public String getName() {
        waitForVisible(productName);
        return getText(productName);
    }

    /** Ambil harga produk */
    public String getPrice() {
        waitForVisible(productPrice);
        return getText(productPrice);
    }

    /** Ambil deskripsi produk */
    public String getDescription() {
        waitForVisible(productDescription);
        return getText(productDescription);
    }

    /** Cek apakah gambar produk tampil */
    public boolean isImageDisplayed() {
        return isDisplayed(productImage);
    }

    // ================= PAGE ACTIONS =================

    /** Set jumlah quantity */
    public void setQuantity(int quantity) {
        enterText(quantityInput, String.valueOf(quantity));
    }

    /** Tambah produk ke cart */

// ================= PAGE ACTIONS =================

    /** Tambah produk ke cart dengan multiple fallback */
    public void addToCart() {
        try {
            // Coba dengan ID pertama
            if (isDisplayed(addToCartButton)) {
                click(addToCartButton);
                return;
            }
        } catch (Exception e) {
            // Coba dengan selector lain
        }

        // Coba cari tombol dengan text "Add to cart"
        try {
            List<WebElement> buttons = driver.findElements(
                    By.xpath("//input[@value='Add to cart'] | //button[contains(text(), 'Add to cart')] | //a[contains(text(), 'Add to cart')]")
            );

            for (WebElement button : buttons) {
                if (button.isDisplayed()) {
                    button.click();
                    return;
                }
            }
        } catch (Exception e) {
            // Coba cara lain
        }

        // Coba gunakan list dari @FindBy
        for (WebElement button : addToCartButtons) {
            try {
                if (button.isDisplayed()) {
                    button.click();
                    return;
                }
            } catch (Exception e) {
                // Continue
            }
        }

        // Jika semua gagal, throw exception
        throw new RuntimeException("Add to cart button not found");
    }

    /** Versi cepat tanpa wait panjang */
    public void quickAddToCart() {
        // Cari langsung dengan JavaScript atau XPath
        try {
            JavascriptExecutor js = (JavascriptExecutor) driver;
            js.executeScript(
                    "var buttons = document.querySelectorAll('input[value=\"Add to cart\"], .add-to-cart-button, [id*=\"add-to-cart\"]');" +
                            "if (buttons.length > 0) buttons[0].click();"
            );
        } catch (Exception e) {
            // Fallback ke metode biasa
            addToCart();
        }
    }

    /** Klik link shopping cart */
    public void goToCart() {
        try {
            click(cartLink);
        } catch (Exception e) {
            System.out.println("Cart link not found: " + e.getMessage());
        }
    }

    // ================= VERIFICATION =================

    /** Ambil pesan notifikasi */
    public String getNotification() {
        try {
            waitForVisible(notificationMessage);
            return getText(notificationMessage);
        } catch (Exception e) {
            return "";
        }
    }

    /** Cek apakah produk berhasil ditambahkan ke cart */
    public boolean isAddedToCart() {
        try {
            String message = getNotification();
            return message.contains("added to your shopping cart");
        } catch (Exception e) {
            return false;
        }
    }

    // ================= GIFT CARD METHODS =================

    /** Cek apakah produk ini Gift Card */
    public boolean isGiftCard() {
        try {
            // Cek berdasarkan elemen yang unik untuk Gift Card
            List<WebElement> elements = driver.findElements(
                    By.xpath("//label[contains(text(), 'Recipient') or contains(text(), 'Sender') or " +
                            "contains(text(), 'Gift Card')]")
            );

            // Juga cek di nama produk
            String productName = getName().toLowerCase();
            boolean nameContainsGiftCard = productName.contains("gift") && productName.contains("card");

            return !elements.isEmpty() || nameContainsGiftCard;

        } catch (Exception e) {
            return false;
        }
    }

    /** Isi form Gift Card */
    public void fillGiftCardDetails(String recipientName, String recipientEmail,
                                    String senderName, String senderEmail, String message) {
        try {
            // Isi field yang umum untuk Gift Card
            enterGiftCardField("Recipient's Name", recipientName);
            enterGiftCardField("Recipient's Email", recipientEmail);
            enterGiftCardField("Your Name", senderName);
            enterGiftCardField("Your Email", senderEmail);
            enterGiftCardField("Message", message);

        } catch (Exception e) {
            throw new RuntimeException("Failed to fill gift card form: " + e.getMessage());
        }
    }

    /** Helper untuk mengisi field Gift Card */
    private void enterGiftCardField(String fieldLabel, String value) {
        try {
            // Cari label dan field terkait
            List<WebElement> labels = driver.findElements(By.tagName("label"));
            for (WebElement label : labels) {
                if (label.getText().contains(fieldLabel)) {
                    // Coba beberapa cara untuk menemukan input field
                    try {
                        String forId = label.getAttribute("for");
                        if (forId != null && !forId.isEmpty()) {
                            WebElement input = driver.findElement(By.id(forId));
                            input.clear();
                            input.sendKeys(value);
                            return;
                        }
                    } catch (Exception e) {
                        // Coba cara lain
                    }

                    // Cari input di sebelah label
                    try {
                        WebElement input = driver.findElement(
                                By.xpath("//label[contains(text(), '" + fieldLabel + "')]/following-sibling::input")
                        );
                        input.clear();
                        input.sendKeys(value);
                        return;
                    } catch (Exception e) {
                        // Coba textarea untuk Message
                        if (fieldLabel.equals("Message")) {
                            WebElement textarea = driver.findElement(
                                    By.xpath("//label[contains(text(), 'Message')]/following-sibling::textarea")
                            );
                            textarea.clear();
                            textarea.sendKeys(value);
                            return;
                        }
                    }
                }
            }

            // Jika tidak ditemukan dengan label, coba dengan placeholder atau name
            System.out.println("Field not found for: " + fieldLabel);

        } catch (Exception e) {
            System.out.println("Error filling field " + fieldLabel + ": " + e.getMessage());
        }
    }

    private void fillGiftCardForm(String recipientName, String recipientEmail,
                                  String senderName, String senderEmail, String message) {
        try {
            // Coba beberapa kemungkinan locator
            fillGiftCardFieldWithMultipleSelectors("Recipient's Name", recipientName);
            fillGiftCardFieldWithMultipleSelectors("Recipient's Email", recipientEmail);
            fillGiftCardFieldWithMultipleSelectors("Your Name", senderName);
            fillGiftCardFieldWithMultipleSelectors("Your Email", senderEmail);
            fillGiftCardFieldWithMultipleSelectors("Message", message);

        } catch (Exception e) {
            System.out.println("Error filling gift card form: " + e.getMessage());
            // Coba fallback method
            fillGiftCardFormFallback(recipientName, recipientEmail, senderName, senderEmail, message);
        }
    }

    private void fillGiftCardFieldWithMultipleSelectors(String fieldLabel, String value) {
        // List semua kemungkinan cara untuk menemukan field
        String[] possibleSelectors = {
                // Try by placeholder
                "input[placeholder*='" + fieldLabel + "']",
                "textarea[placeholder*='" + fieldLabel + "']",

                // Try by name attribute (case insensitive)
                "input[name*='" + fieldLabel.toLowerCase().replace("'", "").replace(" ", "") + "']",
                "textarea[name*='" + fieldLabel.toLowerCase().replace("'", "").replace(" ", "") + "']",

                // Try by id attribute
                "input[id*='" + fieldLabel.toLowerCase().replace("'", "").replace(" ", "") + "']",
                "textarea[id*='" + fieldLabel.toLowerCase().replace("'", "").replace(" ", "") + "']",

                // Try by class containing field name
                "input[class*='" + fieldLabel.toLowerCase().replace("'", "").replace(" ", "") + "']",
                "textarea[class*='" + fieldLabel.toLowerCase().replace("'", "").replace(" ", "") + "']",
        };

        for (String selector : possibleSelectors) {
            try {
                WebElement field = driver.findElement(By.cssSelector(selector));
                if (field.isDisplayed()) {
                    field.clear();
                    field.sendKeys(value);
                    System.out.println("Field '" + fieldLabel + "' filled using selector: " + selector);
                    return;
                }
            } catch (Exception e) {
                // Try next selector
            }
        }

        System.out.println("Field not found for label: " + fieldLabel);
    }

    private void fillGiftCardFormFallback(String recipientName, String recipientEmail,
                                          String senderName, String senderEmail, String message) {
        System.out.println("Trying fallback method for Gift Card form...");

        // Coba temukan semua input fields di halaman dan isi berdasarkan urutan
        try {
            List<WebElement> textInputs = driver.findElements(
                    By.cssSelector("input[type='text'], input[type='email'], textarea")
            );

            System.out.println("Found " + textInputs.size() + " text input fields");

            // Asumsikan urutan field (ini risky, tapi bisa dicoba)
            if (textInputs.size() >= 5) {
                textInputs.get(0).sendKeys(recipientName);      // Recipient's Name
                textInputs.get(1).sendKeys(recipientEmail);     // Recipient's Email
                textInputs.get(2).sendKeys(senderName);         // Your Name
                textInputs.get(3).sendKeys(senderEmail);        // Your Email
                textInputs.get(4).sendKeys(message);            // Message
                System.out.println("Form filled using fallback order method");
            }
        } catch (Exception e) {
            System.out.println("Fallback also failed: " + e.getMessage());
        }
    }

    private void debugGiftCardForm() {
        try {
            // Execute JavaScript to find all form elements
            JavascriptExecutor js = (JavascriptExecutor) driver;

            // Find all labels
            String labelsScript = "return Array.from(document.querySelectorAll('label')).map(l => l.textContent.trim())";
            List<String> labels = (List<String>) js.executeScript(labelsScript);
            System.out.println("All labels on page: " + labels);

            // Find all input fields with their attributes
            String inputsScript = "return Array.from(document.querySelectorAll('input, textarea')).map(el => ({ " +
                    "tag: el.tagName, " +
                    "type: el.type, " +
                    "id: el.id, " +
                    "name: el.name, " +
                    "placeholder: el.placeholder, " +
                    "className: el.className " +
                    "}))";
            List<Map<String, String>> inputs = (List<Map<String, String>>) js.executeScript(inputsScript);
            System.out.println("All input fields: " + inputs);

            // Screenshot untuk debugging
            ScreenshotUtil.captureScreenshot(driver, "gift_card_form_debug");

        } catch (Exception e) {
            System.out.println("Debug failed: " + e.getMessage());
        }
    }

}
