package com.testinium.beymen.pages;

import com.testinium.beymen.core.BasePage;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SearchResultsPage extends BasePage {

    private static final Logger log = LogManager.getLogger(SearchResultsPage.class);

    private final By listContainer = By.id("productList");
    private final By productCards  = By.cssSelector("#productList .o-productList__itemWrapper .m-productCard");

    private final By cardPhotoLink = By.cssSelector(".m-productCard_photo a");

    private final By resultHeading = By.cssSelector("h1");

    public SearchResultsPage(WebDriver driver) {
        super(driver);
    }

    public ProductPage clickFirstProduct() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        wait.until(ExpectedConditions.visibilityOfElementLocated(listContainer));
        log.info("Arama sonuçları yüklendi, ürün kartları bekleniyor...");
        wait.until(ExpectedConditions.numberOfElementsToBeMoreThan(productCards, 0));

        List<WebElement> cards = driver.findElements(productCards);
        WebElement first = cards.get(0);

        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", first);

        try {
            first.click();
            log.info("İlk ürün kartına tıklandı.");
        } catch (WebDriverException e) { // multi-catch karmaşasına gerek yok, tek tip yeter
            try {
                first.findElement(cardPhotoLink).click();
            } catch (NoSuchElementException ignore) {
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", first);
            }
        }
        return new ProductPage(driver);
    }

    public boolean isLoadedForQuery(String expectedQuery) {
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlContains("/search?q="));
        String urlDecoded = URLDecoder.decode(driver.getCurrentUrl(), StandardCharsets.UTF_8);
        boolean urlOk = urlDecoded.toLowerCase().contains("/search?q=" + expectedQuery.toLowerCase());

        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(listContainer));
        boolean hasItems = driver.findElements(productCards).size() > 0;

        boolean headingOk = true;
        try {
            String h = driver.findElement(resultHeading).getText();
            headingOk = h != null && h.toLowerCase().contains(expectedQuery.toLowerCase());
        } catch (Exception ignored) {}

        return urlOk && hasItems && headingOk;
    }
}
