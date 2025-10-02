package com.testinium.beymen.pages;

import com.testinium.beymen.core.BasePage;
import com.testinium.beymen.utils.PriceUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import java.time.Duration;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.util.List;
import org.openqa.selenium.WebElement;
import java.util.Locale;


public class CartPage extends BasePage {
    private static final Logger log = LogManager.getLogger(CartPage.class);

    private final By unitPrice = By.cssSelector("span.priceBox__salePrice");
    private final By quantitySelect = By.cssSelector("select[id^='quantitySelect']");
    private final By removeBtn = By.cssSelector("button.m-basket__remove, button[id^='removeCartItemBtn']");
    private final By cartContent = By.cssSelector("div.m-basket__content");
    private final By cartItems     = By.cssSelector("div.m-basket__item");
    private final By emptyCartTitleAny= By.cssSelector("#emptyCart .m-empty__messageTitle, .m-empty__messageTitle");
    private static final Locale TR = new Locale("tr", "TR");


    public CartPage(WebDriver driver) { super(driver); }

    private WebDriverWait waitShort() {
        return new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public double getUnitPrice() {
        String text = waitShort().until(ExpectedConditions.visibilityOfElementLocated(unitPrice)).getText().trim();
        double price = PriceUtils.parsePrice(text);
        log.info("Sepette okunan birim fiyat: {} (raw: {})", price, text);
        return price;
    }

    public CartPage setQuantityTo(int n) {
        WebElement content = waitShort().until(ExpectedConditions.presenceOfElementLocated(cartContent));

        WebElement selectEl = waitShort().until(ExpectedConditions.elementToBeClickable(quantitySelect));
        new org.openqa.selenium.support.ui.Select(selectEl).selectByValue(String.valueOf(n));
        log.info("Sepette adet {} seçildi.", n);

        waitShort().until(ExpectedConditions.stalenessOf(content));

        waitShort().until(driver -> {
            WebElement el = driver.findElement(quantitySelect);
            String val = new org.openqa.selenium.support.ui.Select(el)
                    .getFirstSelectedOption().getAttribute("value");
            return String.valueOf(n).equals(val);
        });
        return this;
    }


    public boolean isQuantity(int n) {
        WebElement el = waitShort().until(ExpectedConditions.presenceOfElementLocated(quantitySelect));
        org.openqa.selenium.support.ui.Select s = new org.openqa.selenium.support.ui.Select(el);
        String val = s.getFirstSelectedOption().getAttribute("value");
        if (val == null || val.isEmpty()) {
            val = s.getFirstSelectedOption().getText().replaceAll("\\D+", "");
        }
        boolean ok = String.valueOf(n).equals(val);
        log.info("Sepette görünen adet: {} -> beklenen: {} (match: {})", val, n, ok);
        return ok;
    }

    public CartPage removeItem() {
        WebElement content = waitShort().until(ExpectedConditions.presenceOfElementLocated(cartContent));

        WebElement btn = waitShort().until(
                ExpectedConditions.refreshed(ExpectedConditions.elementToBeClickable(removeBtn))
        );
        try {
            btn.click();
        } catch (WebDriverException e) {
            btn = waitShort().until(
                    ExpectedConditions.refreshed(ExpectedConditions.elementToBeClickable(removeBtn))
            );
            try {
                btn.click();
            } catch (WebDriverException ignore) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
            }
        }
        log.info("Sepetten 'Sil' tıklandı.");

        try { waitShort().until(ExpectedConditions.stalenessOf(content)); } catch (TimeoutException ignore) {}

        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        wait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(emptyCartTitleAny),
                ExpectedConditions.numberOfElementsToBe(cartItems, 0)
        ));
        return this;
    }


    public boolean isEmpty() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(12)); // "az beklesin"
        try {
            return wait.until(d -> isEmptySnapshot());
        } catch (TimeoutException e) {
            log.info("Boş sepet koşulu zaman aşımına uğradı.");
            return false;
        }
    }

    private boolean isEmptySnapshot() {
        List<WebElement> titles = driver.findElements(emptyCartTitleAny);
        if (!titles.isEmpty() && titles.get(0).isDisplayed()) {
            String txt = titles.get(0).getText().trim();
            String norm = txt.toLowerCase(TR);
            boolean ok = norm.contains("sepetinizde ürün bulunmamaktadır");
            log.info("Boş sepet mesajı: '{}' (match: {})", txt, ok);
            if (ok) return true;
        }

        boolean noItems = driver.findElements(cartItems).isEmpty();
        if (noItems) {
            log.info("Sepette ürün kartı kalmadı (0 adet).");
            return true;
        }

        return false;
    }
}
