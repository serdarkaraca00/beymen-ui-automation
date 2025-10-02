package com.testinium.beymen.pages;

import com.testinium.beymen.core.BasePage;
import com.testinium.beymen.utils.PriceUtils;
import com.testinium.beymen.utils.TxtWriter;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.time.Duration;
import java.util.List;
import java.util.Random;

public class ProductPage extends BasePage {

    private static final Logger log = LogManager.getLogger(ProductPage.class);
    private final By brand      = By.cssSelector("h1.o-productDetail__title a.o-productDetail__brandLink");
    private final By description= By.cssSelector("h1.o-productDetail__title span.o-productDetail__description");

    private final By priceNew   = By.id("priceNew");
    private final By sizeContainer = By.cssSelector("div[data-variation-size] #sizes .m-variation");
    private final By availableSizes = By.cssSelector("#sizes .m-variation .m-variation__item:not(.disabled)");
    private final By addBasketBtn = By.id("addBasket");
    private final By goToCartNotif = By.cssSelector("div.m-notification.success");
    private final By goToCartBtn   = By.cssSelector("div.m-notification.success button.m-notification__button.btn");


    public ProductPage(WebDriver driver) { super(driver); }

    private WebDriverWait waitShort() {
        return new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public String getBrand() {
        return waitShort().until(ExpectedConditions.visibilityOfElementLocated(brand)).getText().trim();
    }

    public String getDescription() {
        return waitShort().until(ExpectedConditions.visibilityOfElementLocated(description)).getText().trim();
    }

    public String getPriceText() {
        return waitShort().until(ExpectedConditions.visibilityOfElementLocated(priceNew)).getText().trim();
    }

    public double getPriceAsNumber() {
        return PriceUtils.parsePrice(getPriceText());
    }

    public ProductPage writeInfoToTxt() {
        String line = getBrand() + " | " + getDescription() + " | " + getPriceText();
        TxtWriter.append("product-info.txt", line);
        log.info("Ürün bilgisi TXT'ye yazıldı: {}", line);
        return this;
    }

    public String chooseRandomAvailableSize() {
        waitShort().until(ExpectedConditions.visibilityOfElementLocated(sizeContainer));
        waitShort().until(driver -> driver.findElements(availableSizes).size() > 0);

        List<WebElement> sizes = driver.findElements(availableSizes);
        int pick = new Random().nextInt(sizes.size());
        WebElement chosen = sizes.get(pick);

        String sizeText = chosen.getText().trim();

        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", chosen);
        try {
            chosen.click();
        } catch (WebDriverException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", chosen);
        }
        log.info("Seçilen beden: {}", sizeText);
        return sizeText;
    }


    public ProductPage addToCart() {
        WebElement btn = waitShort().until(ExpectedConditions.elementToBeClickable(addBasketBtn));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", btn);
        try {
            btn.click();
        } catch (WebDriverException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
        }
        log.info("Sepete Ekle butonuna basıldı.");
        return this;
    }

    public CartPage goToCart() {
        waitShort().until(ExpectedConditions.visibilityOfElementLocated(goToCartNotif));
        WebElement btn = waitShort().until(ExpectedConditions.elementToBeClickable(goToCartBtn));

        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", btn);
        try {
            btn.click();
        } catch (WebDriverException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
        }
        log.info("‘Sepete Git’ butonuna tıklandı.");
        return new CartPage(driver);
    }
}
