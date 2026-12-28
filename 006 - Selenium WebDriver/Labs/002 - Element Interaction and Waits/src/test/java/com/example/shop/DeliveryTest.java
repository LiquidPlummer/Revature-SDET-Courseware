package com.example.shop;

import java.nio.file.Path;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

class DeliveryTest {

    private WebDriver driver;

    @BeforeEach
    void setUp() {
        driver = new ChromeDriver();
        driver.get(Path.of("pages/delivery.html").toUri().toString());
    }

    @AfterEach
    void tearDown() {
        driver.quit();
    }
}
