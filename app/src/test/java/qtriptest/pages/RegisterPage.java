package qtriptest.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class RegisterPage {
    WebDriver driver;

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
        new WebDriverWait(driver, 10)
                .until(ExpectedConditions.visibilityOfElementLocated(emailLocator))
                .sendKeys(email);
        driver.findElement(passwordLocator).sendKeys(password);
        driver.findElement(confirmPasswordLocator).sendKeys(confirmPassword);
        driver.findElement(registerButtonLocator).click();

        // Wait for redirect to login page after registration
        try {
            new WebDriverWait(driver, 10)
                    .until(ExpectedConditions.urlContains("login"));
        } catch (Exception e) {
            // Dismiss any alert (e.g., "Failed - Email already exists") before navigating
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
