package qtriptest.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class HomePage {
    WebDriver driver;

    By registerLinkLocator = By.xpath("//a[contains(@href,'register')]");
    By logoutLocator = By.xpath("//a[contains(text(),'Logout') or contains(text(),'logout')]");

    public HomePage(WebDriver driver) {
        this.driver = driver;
    }

    public void navigateTo(String url) {
        driver.get(url);
    }

    public RegisterPage clickRegister() {
        new WebDriverWait(driver, 10)
                .until(ExpectedConditions.elementToBeClickable(registerLinkLocator))
                .click();
        return new RegisterPage(driver);
    }

    public boolean isLoggedIn() {
        try {
            new WebDriverWait(driver, 10)
                    .until(ExpectedConditions.visibilityOfElementLocated(logoutLocator));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public void logout() {
        new WebDriverWait(driver, 10)
                .until(ExpectedConditions.elementToBeClickable(logoutLocator))
                .click();
    }

    public boolean isLoggedOut() {
        try {
            new WebDriverWait(driver, 10)
                    .until(ExpectedConditions.visibilityOfElementLocated(registerLinkLocator));
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
