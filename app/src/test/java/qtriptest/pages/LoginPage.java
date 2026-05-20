package qtriptest.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class LoginPage {
    WebDriver driver;

    By emailLocator = By.xpath("//input[@type='email']");
    By passwordLocator = By.xpath("//input[@type='password']");
    By loginButtonLocator = By.xpath("//button[@type='submit']");
    By logoutLocator = By.xpath("//*[contains(text(),'Logout') or contains(text(),'logout')]");
    By registerLinkLocator = By.xpath("//a[contains(@href,'register')]");

    public LoginPage(WebDriver driver) {
        this.driver = driver;
    }

    public boolean isLoaded() {
        try {
            new WebDriverWait(driver, 10)
                    .until(ExpectedConditions.visibilityOfElementLocated(emailLocator));
            return driver.getCurrentUrl().contains("login");
        } catch (Exception e) {
            return false;
        }
    }

    public boolean login(String email, String password) {
        new WebDriverWait(driver, 10)
                .until(ExpectedConditions.visibilityOfElementLocated(emailLocator))
                .sendKeys(email);
        driver.findElement(passwordLocator).sendKeys(password);
        driver.findElement(loginButtonLocator).click();
        try {
            // Verify logged in by waiting for URL to leave the login page
            new WebDriverWait(driver, 10)
                    .until(ExpectedConditions.not(ExpectedConditions.urlContains("login")));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean logout() {
        try {
            new WebDriverWait(driver, 10)
                    .until(ExpectedConditions.elementToBeClickable(logoutLocator))
                    .click();
            // Verify logged out by waiting for register/login links to reappear
            new WebDriverWait(driver, 10)
                    .until(ExpectedConditions.visibilityOfElementLocated(registerLinkLocator));
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
