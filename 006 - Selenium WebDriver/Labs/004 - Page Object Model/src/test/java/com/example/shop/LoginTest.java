package com.example.shop;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

class LoginTest {

    private WebDriver driver;

    @BeforeEach
    void setUp() {
        driver = new ChromeDriver();
        driver.get(Path.of("pages/login.html").toUri().toString());
    }

    @AfterEach
    void tearDown() {
        driver.quit();
    }

    @Test
    void validLoginOpensTheAccountPage() {
        driver.findElement(By.id("username")).sendKeys("tester");
        driver.findElement(By.id("password")).sendKeys("secret123");
        driver.findElement(By.id("sign-in")).click();

        assertEquals("My account", driver.findElement(By.tagName("h1")).getText());
    }

    @Test
    void wrongPasswordShowsAnError() {
        driver.findElement(By.id("username")).sendKeys("tester");
        driver.findElement(By.id("password")).sendKeys("wrong");
        driver.findElement(By.id("sign-in")).click();

        assertEquals("Wrong username or password.", driver.findElement(By.id("error")).getText());
    }

    @Test
    void signOutReturnsToTheLoginPage() {
        driver.findElement(By.id("username")).sendKeys("tester");
        driver.findElement(By.id("password")).sendKeys("secret123");
        driver.findElement(By.id("sign-in")).click();
        driver.findElement(By.linkText("Sign out")).click();

        assertEquals("Sign in - Practice Shop", driver.getTitle());
    }
}
