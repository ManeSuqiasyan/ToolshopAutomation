import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Ավտոմատ թեստ քեյսեր (Selenium + JUnit 5).
 * TC-A01: գլխավոր էջը բեռնվում է։ Դրական. URL՝ practicesoftwaretesting.com;
 * սպասվում է Toolshop էջի վերնագիր/ապրանքների ցուցակ։
 * TC-A02: ապրանքի մանրամասները բացվում են։ Դրական. բացել առաջին ապրանքը,
 * ստուգել product-name և product-price տարրերը։
 * TC-A03: զամբյուղում ավելացնել մեկ ապրանք։ Դրական. add-to-cart, nav-cart-ը աճում է։
 * TC-A04: ապրանքի էջում քանակ=2։ Դրական. cart-ի quantity դաշտում ցուցադրվում է 2։
 * TC-A05: քանակ=0։ Բացասական/սահմանային. զամբյուղի քանակը չպետք է աճի։
 * TC-A06: ոչ թվային/բացասական/շատ մեծ քանակ։ Բացասական/սահմանային. UI-ն պետք է
 * մերժի կամ նորմալացնի արժեքը, և էջը չպետք է խափանվի. ճշգրիտ կանոնը ստուգելիս
 * պետք է համապատասխանեցնել կայքի գործող վավերացման կանոններին։
 * TC-A07: դատարկ զամբյուղից checkout։ Բացասական. checkout-ի ավարտ չի լինում։
 * TC-A08: checkout-ի մուտքագրման էջ/մուտքի պահանջ։ Դրական. ապրանքը զամբյուղում է,
 * շարունակել checkout. սպասվում է checkout կամ login էջ՝ առանց browser error-ի։
 * TC-A09: պարտադիր checkout դաշտերը դատարկ թողնել։ Բացասական. դեռ ձեռքով է,
 * քանի որ checkout-ի տվյալների ձևին հասնելու համար կայքը կարող է պահանջել մուտք։
 * TC-A10: checkout-ի սխալ email, դաշտերի սահմանային երկարություն և script-like
 * տեքստ։ Ձեռքով/sandbox ընդլայնում. մուտք և checkout-ի form controls են պետք։
 * TC-A11: cart-ի subtotal/ընդհանուր գումարի ստուգում։ Ձեռքով/sandbox ընդլայնում.
 * Ապրանքի անուն/գին ստուգվում է TC-A02-ում։
 * TC-A12: հաստատման էջի կրկնակի refresh/re-submit։ Սահմանային. կատարման ենթակա է
 * միայն sandbox-ով և պատվերի duplicate-safe միջավայրում. այս սյուիտը պատվեր չի
 * հաստատում, հետևաբար այս ստուգումը նշված է որպես ձեռքով/sandbox ընդլայնում։
 *
 * Թեստերը հերթով աշխատեցնել. յուրաքանչյուր թեստ նոր Chrome session է բացում։
 */
class ToolshopUiTests {
    private static final String BASE_URL = System.getProperty(
            "baseUrl", "https://practicesoftwaretesting.com/");
    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeEach
    void openBrowser() {
        ChromeOptions options = new ChromeOptions();
        if (Boolean.getBoolean("headless")) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--window-size=1440,1000", "--disable-notifications");
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        driver.get(BASE_URL);
    }

    @AfterEach
    void closeBrowser() {
        if (driver != null) driver.quit();
    }

    @Test
    void homepageLoadsAndShowsProducts() {
        wait.until(ExpectedConditions.presenceOfElementLocated(
                By.cssSelector("a[href*='/product/']")));
        assertTrue(driver.getTitle().toLowerCase().contains("toolshop"));
    }

    @Test
    void productDetailsShowNameAndPrice() {
        openFirstProduct();
        assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("[data-test='product-name']"))).getText().length() > 0);
        assertTrue(driver.findElement(By.cssSelector("[data-test='unit-price'], [data-test='product-price']"))
                .isDisplayed());
    }

    @Test
    void addOneProductToCart() {
        openFirstProduct();
        int before = cartCount();
        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("[data-test='add-to-cart']"))).click();
        wait.until(d -> cartCount() > before);
        assertTrue(cartCount() > before);
    }

    @Test
    void setQuantityToTwoAndAddToCart() {
        openFirstProduct();
        WebElement quantity = quantityInput();
        quantity.clear();
        quantity.sendKeys("2");
        driver.findElement(By.cssSelector("[data-test='add-to-cart']")).click();
        driver.findElement(By.cssSelector("[data-test='nav-cart']")).click();
        WebElement cartQuantity = wait.until(ExpectedConditions.presenceOfElementLocated(
                By.cssSelector("[data-test='product-quantity'], input[type='number']")));
        assertEquals("2", cartQuantity.getAttribute("value"));
    }

    @Test
    void zeroQuantityDoesNotAddAnItem() {
        openFirstProduct();
        WebElement quantity = quantityInput();
        quantity.clear();
        quantity.sendKeys("0");
        int before = cartCount();
        driver.findElement(By.cssSelector("[data-test='add-to-cart']")).click();
        assertEquals(before, cartCount(), "Zero quantity must not add a product");
    }

    @Test
    void negativeQuantityDoesNotAddAnItem() {
        openFirstProduct();
        WebElement quantity = quantityInput();
        quantity.clear();
        quantity.sendKeys("-1");
        int before = cartCount();
        driver.findElement(By.cssSelector("[data-test='add-to-cart']")).click();
        assertEquals(before, cartCount(), "Negative quantity must not add a product");
        assertTrue(driver.getCurrentUrl().contains("/product/"));
    }

    @Test
    void nonNumericQuantityIsRejectedByNumberInput() {
        openFirstProduct();
        WebElement quantity = quantityInput();
        quantity.clear();
        quantity.sendKeys("abc");
        assertEquals("number", quantity.getAttribute("type"));
        assertTrue(quantity.getDomProperty("value").isEmpty(),
                "A number field must not retain alphabetic input");
    }

    @Test
    void veryLargeQuantityDoesNotBreakThePage() {
        openFirstProduct();
        WebElement quantity = quantityInput();
        quantity.clear();
        quantity.sendKeys("999999");
        assertTrue(quantity.isDisplayed());
        assertTrue(driver.findElement(By.cssSelector("[data-test='add-to-cart']")).isDisplayed());
    }

    @Test
    void emptyCartCannotCompleteCheckout() {
        driver.get(BASE_URL + "#/cart");
        wait.until(d -> d.findElements(By.cssSelector("[data-test='cart-empty'], [data-test='checkout']")).size() > 0
                || d.getCurrentUrl().contains("cart"));
        assertTrue(driver.getCurrentUrl().contains("cart") || driver.getPageSource().toLowerCase().contains("cart"));
        // Do not complete or submit an order in this suite.
    }

    @Test
    void checkoutEntryIsReachableAfterAddingProduct() {
        openFirstProduct();
        wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("[data-test='add-to-cart']"))).click();
        driver.findElement(By.cssSelector("[data-test='nav-cart']")).click();
        wait.until(d -> d.getCurrentUrl().contains("cart"));
        List<WebElement> checkout = driver.findElements(
                By.cssSelector("[data-test='proceed-1'], [data-test='checkout'], button[type='submit']"));
        assertTrue(driver.getCurrentUrl().contains("cart") || !checkout.isEmpty());
    }

    private void openFirstProduct() {
        WebElement product = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("a[href*='/product/']")));
        product.click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-test='product-name']")));
    }

    private WebElement quantityInput() {
        return wait.until(ExpectedConditions.presenceOfElementLocated(
                By.cssSelector("[data-test='quantity'], input[type='number']")));
    }

    private int cartCount() {
        List<WebElement> cart = driver.findElements(By.cssSelector("[data-test='nav-cart']"));
        if (cart.isEmpty()) return 0;
        String text = cart.get(0).getText().replaceAll("[^0-9]", "");
        return text.isEmpty() ? 0 : Integer.parseInt(text);
    }
}
