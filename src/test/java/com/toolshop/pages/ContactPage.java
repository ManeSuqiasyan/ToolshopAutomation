package com.toolshop.pages;

import com.toolshop.testdata.ContactFormData;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.util.Locale;

/** Page Object: Contact page locators and user-facing actions. */
public class ContactPage {
    private static final String BASE_URL = System.getProperty(
            "baseUrl", "https://practicesoftwaretesting.com/");

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By firstName = testId("first-name");
    private final By lastName = testId("last-name");
    private final By email = testId("email");
    private final By subject = testId("subject");
    private final By message = testId("message");
    private final By submit = testId("contact-submit");
    private final By success = By.cssSelector(
            "[data-test='contact-success'], .alert-success");

    public ContactPage(WebDriver driver, WebDriverWait wait) {
        this.driver = driver;
        this.wait = wait;
    }

    public ContactPage open() {
        driver.get(BASE_URL + "contact");
        wait.until(ExpectedConditions.visibilityOfElementLocated(firstName));
        return this;
    }

    public boolean isFormDisplayed() {
        return isDisplayed(firstName) && isDisplayed(lastName) && isDisplayed(email)
                && isDisplayed(subject) && isDisplayed(message) && isDisplayed(submit);
    }

    public ContactPage fill(ContactFormData data) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(firstName)).sendKeys(data.firstName());
        driver.findElement(lastName).sendKeys(data.lastName());
        driver.findElement(email).sendKeys(data.email());
        selectFirstAvailableSubject();
        driver.findElement(message).sendKeys(data.message());
        return this;
    }

    public ContactPage submit() {
        wait.until(ExpectedConditions.elementToBeClickable(submit)).click();
        return this;
    }

    public String getValidationError(String field) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(testId(field + "-error")))
                .getText().trim();
    }

    public boolean hasSuccessMessage() {
        return driver.findElements(success).stream().anyMatch(WebElement::isDisplayed);
    }

    public String getSuccessMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(success)).getText().trim();
    }

    public String getEmailValidationError() {
        return getValidationError("email");
    }

    private void selectFirstAvailableSubject() {
        Select subjectSelect = new Select(wait.until(
                ExpectedConditions.visibilityOfElementLocated(subject)));
        if (subjectSelect.getOptions().size() <= 1) {
            throw new IllegalStateException("Contact subject list has no selectable values");
        }
        subjectSelect.selectByIndex(1);
    }

    private boolean isDisplayed(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator)).isDisplayed();
    }

    private static By testId(String id) {
        return By.cssSelector("[data-test='" + id.toLowerCase(Locale.ROOT) + "']");
    }
}
