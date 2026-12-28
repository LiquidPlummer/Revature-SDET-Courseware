package com.example.shop;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

public class SignInSteps {

    private WebDriver driver;

    @Before
    public void startBrowser() {
        driver = new ChromeDriver();
    }

    @After
    public void quitBrowser() {
        driver.quit();
    }
}
