package com.testinium.beymen.core;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;

public abstract class BaseTest {
    private static final Logger log = LogManager.getLogger(BaseTest.class);

    @BeforeAll
    static void beforeAll() {
        log.info("=== Test suite starting ===");
        DriverFactory.init();
    }

    @AfterAll
    static void afterAll() {
        DriverFactory.quit();
        log.info("=== Test suite finished ===");
    }
}
