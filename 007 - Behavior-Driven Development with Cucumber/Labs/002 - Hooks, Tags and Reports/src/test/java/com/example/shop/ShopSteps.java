package com.example.shop;

import static org.junit.jupiter.api.Assertions.assertEquals;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;

public class ShopSteps {

    private WebDriver driver;

    @Given("I am on the sign-in page")
    public void iAmOnTheSignInPage() {
        driver = new ChromeDriver();
        new LoginPage(driver).open();
    }

    @Given("I have signed in as {string} with password {string}")
    public void iHaveSignedInAsWithPassword(String username, String password) {
        driver = new ChromeDriver();
        LoginPage login = new LoginPage(driver);
        login.open();
        login.signIn(username, password);
        assertEquals("My account", new AccountPage(driver).heading());
    }

    @When("I sign in as {string} with password {string}")
    public void iSignInAsWithPassword(String username, String password) {
        new LoginPage(driver).signIn(username, password);
    }

    @When("I sign out")
    public void iSignOut() {
        new AccountPage(driver).signOut();
    }

    @Then("I see my account page")
    public void iSeeMyAccountPage() {
        assertEquals("My account", new AccountPage(driver).heading());
        driver.quit();
    }

    @Then("I see the error {string}")
    public void iSeeTheError(String message) {
        assertEquals(message, new LoginPage(driver).errorMessage());
        driver.quit();
    }

    @Then("I am back on the sign-in page")
    public void iAmBackOnTheSignInPage() {
        assertEquals("Sign in - Practice Shop", new LoginPage(driver).title());
        driver.quit();
    }
}
