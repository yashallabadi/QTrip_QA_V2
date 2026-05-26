package qtriptest.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import qtriptest.SeleniumWrapper;

public class RegisterPage {
    WebDriver driver;
    SeleniumWrapper wrapper = new SeleniumWrapper();

    By emailLocator = By.xpath("//input[@type='email']");
    By passwordLocator = By.xpath("(//input[@type='password'])[1]");
    By confirmPasswordLocator = By.xpath("(//input[@type='password'])[2]");
    By registerButtonLocator = By.xpath("//button[@type='submit']");

    public RegisterPage(WebDriver driver) {
        this.driver = driver;
    }

    public boolean isLoaded() {
        try {
            new WebDriverWait(driver, 10)
                    .until(ExpectedConditions.visibilityOfElementLocated(emailLocator));
            return driver.getCurrentUrl().contains("register");
        } catch (Exception e) {
            return false;
        }
    }

    public LoginPage register(String email, String password, String confirmPassword) {
        WebElement emailInput = new WebDriverWait(driver, 10)
                .until(ExpectedConditions.visibilityOfElementLocated(emailLocator));
        wrapper.sendKeys(emailInput, email);

        WebElement passwordInput = wrapper.findElementWithRetry(driver, passwordLocator, 3);
        wrapper.sendKeys(passwordInput, password);

        WebElement confirmPasswordInput = wrapper.findElementWithRetry(driver, confirmPasswordLocator, 3);
        wrapper.sendKeys(confirmPasswordInput, confirmPassword);

        WebElement registerButton = wrapper.findElementWithRetry(driver, registerButtonLocator, 3);
        wrapper.click(registerButton, driver);

        try {
            new WebDriverWait(driver, 10)
                    .until(ExpectedConditions.urlContains("login"));
        } catch (Exception e) {
            try {
                driver.switchTo().alert().accept();
            } catch (Exception alertException) {
                // No alert present
            }
            driver.get("https://qtrip-qa-web.labs.crio.do/pages/login/");
        }

        return new LoginPage(driver);
    }
}
