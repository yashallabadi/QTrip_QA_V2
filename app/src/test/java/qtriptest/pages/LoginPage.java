package qtriptest.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import qtriptest.SeleniumWrapper;

public class LoginPage {
    WebDriver driver;
    SeleniumWrapper wrapper = new SeleniumWrapper();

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
        WebElement emailInput = new WebDriverWait(driver, 10)
                .until(ExpectedConditions.visibilityOfElementLocated(emailLocator));
        wrapper.sendKeys(emailInput, email);

        WebElement passwordInput = wrapper.findElementWithRetry(driver, passwordLocator, 3);
        wrapper.sendKeys(passwordInput, password);

        WebElement loginButton = wrapper.findElementWithRetry(driver, loginButtonLocator, 3);
        wrapper.click(loginButton, driver);

        try {
            new WebDriverWait(driver, 10)
                    .until(ExpectedConditions.not(ExpectedConditions.urlContains("login")));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean logout() {
        try {
            WebElement logoutElem = new WebDriverWait(driver, 10)
                    .until(ExpectedConditions.elementToBeClickable(logoutLocator));
            wrapper.click(logoutElem, driver);
            new WebDriverWait(driver, 10)
                    .until(ExpectedConditions.visibilityOfElementLocated(registerLinkLocator));
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
