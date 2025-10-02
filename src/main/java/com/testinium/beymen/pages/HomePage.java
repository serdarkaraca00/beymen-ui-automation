package com.testinium.beymen.pages;

import com.testinium.beymen.core.BasePage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.Keys;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriverException;
import org.openqa.selenium.TimeoutException;
import java.time.Duration;

public class HomePage extends BasePage {
    private static final Logger log = LogManager.getLogger(HomePage.class);

    private static final String BASE_URL = "https://www.beymen.com/";
    private final By cookieAccept = By.id("onetrust-accept-btn-handler");

    private final By genderPopupClose = By.cssSelector("button.o-modal__closeButton");
    private final By searchInputInitial = By.cssSelector("input.o-header__search--input");
    private final By searchInputActive  = By.id("o-searchSuggestion__input");


    public HomePage(WebDriver driver) { super(driver); }

    public HomePage open() {
        log.info("Opening {}", BASE_URL);
        driver.get(BASE_URL);
        return this;
    }

    public HomePage acceptCookiesIfPresent() {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
            WebElement btn = wait.until(ExpectedConditions.elementToBeClickable(cookieAccept));
            btn.click();
            log.info("Cookie banner accepted.");
        } catch (TimeoutException e) {
            log.debug("Cookie banner not visible within 5 seconds.");
        } catch (NoSuchElementException ignored) {
            log.debug("Cookie banner not present at all.");
        }
        return this;
    }

    public HomePage closeGenderPopupIfPresent() {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
            WebElement x = wait.until(ExpectedConditions.elementToBeClickable(genderPopupClose));
            x.click();
            log.info("Gender popup closed.");
        } catch (TimeoutException | NoSuchElementException e) {
            log.debug("Gender popup not present.");
        } catch (ElementClickInterceptedException e) {
            try {
                log.debug("Click intercepted, retrying close of gender popup...");
                driver.findElement(genderPopupClose).click();
                log.info("Gender popup closed on retry.");
            } catch (Exception ignored) {
                log.warn("Could not close gender popup.");
            }
        }
        return this;
    }

    public boolean isLoaded() {
        boolean ok = driver.getTitle().toLowerCase().contains("beymen");
        log.info("Home page loaded? {}", ok);
        return ok;
    }


    private WebDriverWait waitShort() {
        return new WebDriverWait(driver, Duration.ofSeconds(5));
    }

    private WebElement resolveSearchBox() {
        try {
            return waitShort().until(ExpectedConditions.elementToBeClickable(searchInputActive));
        } catch (TimeoutException e) {
            return waitShort().until(ExpectedConditions.elementToBeClickable(searchInputInitial));
        }
    }

    private void safeClick(WebElement el) {
        try {
            el.click();
        } catch (WebDriverException e) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", el);
        }
    }


    public HomePage typeInSearch(String text) {
        log.info("Typing into search: '{}'", text);

        WebElement box = resolveSearchBox();
        safeClick(box);

        box = resolveSearchBox();

        box.sendKeys(Keys.chord(Keys.CONTROL, "a"));
        box.sendKeys(Keys.DELETE);
        box.sendKeys(text);
        return this;
    }

    public HomePage clearSearch() {
        log.info("Clearing search box");

        WebElement box = resolveSearchBox();
        safeClick(box);
        box = resolveSearchBox();

        box.sendKeys(Keys.chord(Keys.CONTROL, "a"));
        box.sendKeys(Keys.DELETE);
        return this;
    }

    public HomePage pressEnterInSearch() {
        WebElement box = resolveSearchBox();
        box.sendKeys(Keys.ENTER);
        log.info("Pressed ENTER in search box.");
        return this;
    }

}
