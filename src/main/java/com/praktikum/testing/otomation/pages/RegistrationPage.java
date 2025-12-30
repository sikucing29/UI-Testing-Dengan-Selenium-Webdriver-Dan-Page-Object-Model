package com.praktikum.testing.otomation.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import java.util.List;
import java.util.ArrayList;


/**
 * Page Object untuk halaman Registration
 * URL: http://demowebshop.tricentis.com/register
 */
public class RegistrationPage extends BasePage {

    // ================= LOCATORS =================

    @FindBy(linkText = "Register")
    private WebElement registerLink;

    @FindBy(id = "gender-male")
    private WebElement genderMaleRadio;

    @FindBy(id = "gender-female")
    private WebElement genderFemaleRadio;

    @FindBy(id = "FirstName")
    private WebElement firstNameField;

    @FindBy(id = "LastName")
    private WebElement lastNameField;

    @FindBy(id = "Email")
    private WebElement emailField;

    @FindBy(id = "Password")
    private WebElement passwordField;

    @FindBy(id = "ConfirmPassword")
    private WebElement confirmPasswordField;

    @FindBy(id = "register-button")
    private WebElement registerButton;

    @FindBy(className = "result")
    private WebElement successMessage;

    @FindBy(css = "div.page-title h1")
    private WebElement pageTitle;

    // ===== Validation Errors =====

    @FindBy(css = "#FirstName-error")
    private WebElement firstNameError;

    @FindBy(css = "#Email-error")
    private WebElement emailError;

    @FindBy(css = "#Password-error")
    private WebElement passwordError;

    @FindBy(css = "#ConfirmPassword-error")
    private WebElement confirmPasswordError;

    // ================= CONSTRUCTOR =================

    public RegistrationPage(WebDriver driver) {
        super(driver);
    }

    // ================= NAVIGATION =================

    public void navigateToRegisterPage() {
        navigateTo("http://demowebshop.tricentis.com/");
        click(registerLink);
        wait.until(ExpectedConditions.urlContains("/register"));
    }

    // ================= FORM ACTIONS =================

    public void selectGender(String gender) {
        if (gender == null || gender.isEmpty()) {
            throw new IllegalArgumentException("Gender cannot be null or empty");
        }

        if (gender.equalsIgnoreCase("male")) {
            click(genderMaleRadio);
        } else if (gender.equalsIgnoreCase("female")) {
            click(genderFemaleRadio);
        } else {
            throw new IllegalArgumentException("Gender must be 'Male' or 'Female'");
        }
    }

    public void enterFirstName(String firstName) {
        enterText(firstNameField, firstName);
    }

    public void enterLastName(String lastName) {
        enterText(lastNameField, lastName);
    }

    public void enterEmail(String email) {
        enterText(emailField, email);
    }

    public void enterPassword(String password) {
        enterText(passwordField, password);
    }

    public void enterConfirmPassword(String confirmPassword) {
        enterText(confirmPasswordField, confirmPassword);
    }

    public void clickRegisterButton() {
        click(registerButton);
    }

    // ================= DATA GETTERS =================

    public String getSuccessMessage() {
        return getElementText(successMessage);
    }

    public String getPageTitle() {
        return getElementText(pageTitle);
    }

    // ================= VALIDATION ERRORS =================

    public String getFirstNameError() {
        try {
            return getElementText(firstNameError);
        } catch (Exception e) {
            return "";
        }
    }

    public String getEmailError() {
        try {
            return getElementText(emailError);
        } catch (Exception e) {
            return "";
        }
    }

    public String getPasswordError() {
        try {
            return getElementText(passwordError);
        } catch (Exception e) {
            return "";
        }
    }

    public String getConfirmPasswordError() {
        try {
            return getElementText(confirmPasswordError);
        } catch (Exception e) {
            return "";
        }
    }

    // ================= HIGH LEVEL ACTION =================

    public void registerUser(
            String gender,
            String firstName,
            String lastName,
            String email,
            String password
    ) {
        selectGender(gender);
        enterFirstName(firstName);
        enterLastName(lastName);
        enterEmail(email);
        enterPassword(password);
        enterConfirmPassword(password);
        clickRegisterButton();

        // Tunggu hingga salah satu kondisi terjadi (lebih fleksibel)
        wait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOf(successMessage),
                ExpectedConditions.visibilityOf(emailError),
                ExpectedConditions.visibilityOf(firstNameError),
                ExpectedConditions.visibilityOf(passwordError),
                ExpectedConditions.visibilityOf(confirmPasswordError),
                ExpectedConditions.presenceOfElementLocated(By.cssSelector(".validation-summary-errors")),
                ExpectedConditions.presenceOfElementLocated(By.cssSelector(".field-validation-error")),
                ExpectedConditions.urlContains("/registerresult"),
                ExpectedConditions.urlContains("/register"),
                ExpectedConditions.presenceOfElementLocated(By.cssSelector(".page-title"))
        ));
    }

    // ================= VERIFICATION =================

    public boolean isRegistrationSuccessful() {
        return isElementDisplayed(successMessage)
                && getSuccessMessage().contains("Your registration completed");
    }

    public boolean hasValidationErrors() {
        return !getFirstNameError().isEmpty()
                || !getEmailError().isEmpty()
                || !getPasswordError().isEmpty()
                || !getConfirmPasswordError().isEmpty();
    }
    // ================= VALIDATION WAIT METHODS =================

    public void waitForValidationErrors() {
        wait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector("#FirstName-error")),
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".field-validation-error")),
                ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".validation-summary-errors"))
        ));
    }

    public boolean isFirstNameErrorDisplayed() {
        try {
            return firstNameError.isDisplayed() && !firstNameError.getText().isEmpty();
        } catch (Exception e) {
            return false;
        }
    }

    public String getAnyValidationError() {
        try {
            // Coba dapatkan field-specific error pertama
            List<WebElement> fieldErrors = driver.findElements(By.cssSelector(".field-validation-error"));
            for (WebElement error : fieldErrors) {
                if (error.isDisplayed() && !error.getText().isEmpty()) {
                    return error.getText();
                }
            }

            // Coba dapatkan summary error
            WebElement summaryError = driver.findElement(By.cssSelector(".validation-summary-errors"));
            if (summaryError.isDisplayed() && !summaryError.getText().isEmpty()) {
                return summaryError.getText();
            }
        } catch (Exception e) {
            // Do nothing
        }
        return "";
    }


    // Tambahkan metode untuk mendapatkan semua error messages
    public List<String> getAllErrorMessages() {
        List<String> errors = new ArrayList<>();
        try {
            // Field-specific errors
            if (!getFirstNameError().isEmpty()) errors.add("First Name: " + getFirstNameError());
            if (!getEmailError().isEmpty()) errors.add("Email: " + getEmailError());
            if (!getPasswordError().isEmpty()) errors.add("Password: " + getPasswordError());
            if (!getConfirmPasswordError().isEmpty()) errors.add("Confirm Password: " + getConfirmPasswordError());

            // Summary errors
            List<WebElement> summaryErrors = driver.findElements(By.cssSelector(".validation-summary-errors li"));
            for (WebElement error : summaryErrors) {
                if (error.isDisplayed()) {
                    errors.add("Summary: " + error.getText());
                }
            }
        } catch (Exception e) {
            // Ignore errors while collecting errors
        }
        return errors;
    }
}
