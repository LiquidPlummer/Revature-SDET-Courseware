package com.example.shop;

import java.nio.file.Path;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage {

    private static final String ADDRESS = Path.of("pages/login.html").toUri().toString();

    private final WebDriver driver;

    private final By username = By.id("username");
    private final By password = By.id("password");
    private final By signIn = By.id("sign-in");
    private final By error = By.id("error");

    public LoginPage(WebDriver driver) {
        this.driver = driver;
    }

    public void open() {
        driver.get(ADDRESS);
    }

    public void signIn(String user, String pass) {
        driver.findElement(username).sendKeys(user);
        driver.findElement(password).sendKeys(pass);
        driver.findElement(signIn).click();
    }

    public String errorMessage() {
        return driver.findElement(error).getText();
    }

    public String title() {
        return driver.getTitle();
    }
}
