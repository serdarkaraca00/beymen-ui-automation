package com.testinium.beymen.core;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

public final class DriverFactory {
    private static final Logger log = LogManager.getLogger(DriverFactory.class);
    private static final ThreadLocal<WebDriver> TL_DRIVER = new ThreadLocal<>();

    private DriverFactory(){}

    public static void init() {
        if (TL_DRIVER.get() == null) {
            log.info("Initializing ChromeDriver...");
            WebDriverManager.chromedriver().setup();

            ChromeOptions options = new ChromeOptions();
            options.addArguments("--start-maximized", "--disable-notifications");
            log.debug("Chrome options: {}", options.asMap());

            TL_DRIVER.set(new ChromeDriver(options));
            log.info("ChromeDriver is ready.");
        } else {
            log.debug("Driver already initialized for this thread.");
        }
    }

    public static WebDriver get() {
        if (TL_DRIVER.get() == null) {
            log.debug("Driver is null, calling init()...");
            init();
        }
        return TL_DRIVER.get();
    }

    public static void quit() {
        WebDriver d = TL_DRIVER.get();
        if (d != null) {
            try {
                log.info("Quitting WebDriver...");
                d.quit();
            } catch (Exception e) {
                log.warn("Error while quitting WebDriver: {}", e.toString());
            } finally {
                TL_DRIVER.remove();
                log.debug("ThreadLocal driver removed.");
            }
        } else {
            log.debug("quit() called but no driver present.");
        }
    }
}
