package com.example.shop;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class AccountPage {

    private final WebDriver driver;

    private final By heading = By.tagName("h1");
    private final By signOut = By.linkText("Sign out");

    public AccountPage(WebDriver driver) {
        this.driver = driver;
    }

    public String heading() {
        return driver.findElement(heading).getText();
    }

    public void signOut() {
        driver.findElement(signOut).click();
    }
}
