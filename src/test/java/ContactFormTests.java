import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

/** Contact էջի ավտոմատ թեստեր. Test case-երի մանրամասները՝ CONTACT_TEST_CASES.md։ */
class ContactFormTests {
    private static final String BASE_URL = System.getProperty(
            "baseUrl", "https://practicesoftwaretesting.com/");
    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeEach
    void openContactPage() {
        ChromeOptions options = new ChromeOptions();
        if (Boolean.getBoolean("headless")) options.addArguments("--headless=new");
        options.addArguments("--window-size=1440,1000", "--disable-notifications");
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(20));
        driver.get(BASE_URL + "contact");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-test='first-name']")));
    }

    @AfterEach
    void closeBrowser() {
        if (driver != null) driver.quit();
    }

    @Test
    @DisplayName("CT-01 — Contact ձևի դաշտերը ցուցադրվում են")
    void contactFormShowsAllRequiredFields() {
        assertTrue(field("first-name").isDisplayed());
        assertTrue(field("last-name").isDisplayed());
        assertTrue(field("email").isDisplayed());
        assertTrue(field("subject").isDisplayed());
        assertTrue(field("message").isDisplayed());
        assertTrue(field("contact-submit").isDisplayed());
    }

    @Test
    @DisplayName("CT-02 — Դատարկ պարտադիր դաշտերը ցույց են տալիս վավերացման սխալ")
    void emptyFormShowsRequiredFieldErrors() {
        field("contact-submit").click();

        assertErrorContains("first-name-error", "required");
        assertErrorContains("last-name-error", "required");
        assertErrorContains("email-error", "required");
        assertErrorContains("subject-error", "required");
        assertErrorContains("message-error", "required");
    }

    @Test
    @DisplayName("CT-03 — Սխալ email-ը չի ընդունվում")
    void invalidEmailIsRejected() {
        fillValidContactFields("not-an-email");
        field("contact-submit").click();

        WebElement emailError = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("[data-test='email-error']")));
        assertFalse(emailError.getText().isBlank(), "Email դաշտի համար պետք է սխալ ցուցադրվի");
        assertFalse(isSuccessVisible(), "Անվավեր email-ով ձևը չպետք է հաջող ավարտվի");
    }

    @Test
    @DisplayName("CT-04 — Վավեր տվյալներով կապի հարցումն ուղարկվում է")
    void validContactRequestShowsConfirmation() {
        fillValidContactFields("qa.automation@example.com");
        field("contact-submit").click();

        WebElement confirmation = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("[data-test='contact-success'], [role='alert']")));
        assertTrue(confirmation.getText().toLowerCase().contains("thank")
                        || confirmation.getText().toLowerCase().contains("success"),
                "Հաջող ուղարկումից հետո պետք է հաստատման հաղորդագրություն երևա");
    }

    private void fillValidContactFields(String email) {
        field("first-name").sendKeys("QA");
        field("last-name").sendKeys("Automation");
        field("email").sendKeys(email);
        Select subject = new Select(field("subject"));
        assertTrue(subject.getOptions().size() > 1, "Subject ընտրացանկը պետք է ունենա տարբերակներ");
        subject.selectByIndex(1);
        field("message").sendKeys("Automated test message for the contact form validation flow.");
    }

    private WebElement field(String testId) {
        return wait.until(ExpectedConditions.presenceOfElementLocated(
                By.cssSelector("[data-test='" + testId + "']")));
    }

    private void assertErrorContains(String testId, String expected) {
        WebElement error = wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("[data-test='" + testId + "']")));
        assertTrue(error.getText().toLowerCase().contains(expected),
                testId + " պետք է պարունակի '" + expected + "', իրականը՝ " + error.getText());
    }

    private boolean isSuccessVisible() {
        return driver.findElements(By.cssSelector("[data-test='contact-success']")).stream()
                .anyMatch(WebElement::isDisplayed);
    }
}
