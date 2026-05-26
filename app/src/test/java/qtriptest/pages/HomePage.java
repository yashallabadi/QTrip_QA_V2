package qtriptest.pages;

import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import qtriptest.SeleniumWrapper;

public class HomePage {
    WebDriver driver;
    SeleniumWrapper wrapper = new SeleniumWrapper();

    By registerLinkLocator = By.xpath("//a[contains(@href,'register')]");
    By logoutLocator = By.xpath("//a[contains(text(),'Logout') or contains(text(),'logout')]");
    By searchInputLocator = By.id("autocomplete");
    By resultsLocator = By.cssSelector("ul#results li");
    By reservationsLinkLocator = By.xpath("//a[contains(@href,'reservations')]");

    public HomePage(WebDriver driver) {
        this.driver = driver;
    }

    public void navigateTo(String url) {
        wrapper.navigate(driver, url);
    }

    public RegisterPage clickRegister() {
        WebElement elem = new WebDriverWait(driver, 10)
                .until(ExpectedConditions.elementToBeClickable(registerLinkLocator));
        wrapper.click(elem, driver);
        return new RegisterPage(driver);
    }

    public boolean isLoggedIn() {
        try {
            new WebDriverWait(driver, 5)
                    .until(ExpectedConditions.visibilityOfElementLocated(logoutLocator));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public void logout() {
        WebElement elem = new WebDriverWait(driver, 10)
                .until(ExpectedConditions.elementToBeClickable(logoutLocator));
        wrapper.click(elem, driver);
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

    public void searchCity(String cityName) {
        WebElement searchInput = new WebDriverWait(driver, 10)
                .until(ExpectedConditions.visibilityOfElementLocated(searchInputLocator));
        wrapper.sendKeys(searchInput, cityName);
        try { Thread.sleep(1500); } catch (InterruptedException ignored) {}
    }

    public boolean verifyNoSearchResults() {
        try {
            new WebDriverWait(driver, 5)
                    .until(d -> d.findElements(resultsLocator).isEmpty());
            return true;
        } catch (Exception e) {
            List<WebElement> items = driver.findElements(resultsLocator);
            return items.isEmpty();
        }
    }

    public boolean verifyCityInResults(String cityName) {
        try {
            new WebDriverWait(driver, 10)
                    .until(ExpectedConditions.visibilityOfElementLocated(resultsLocator));
            List<WebElement> items = driver.findElements(resultsLocator);
            for (WebElement item : items) {
                if (item.getText().trim().equalsIgnoreCase(cityName)) {
                    return true;
                }
            }
            return false;
        } catch (Exception e) {
            return false;
        }
    }

    public AdventurePage selectCity(String cityName) {
        new WebDriverWait(driver, 10)
                .until(ExpectedConditions.visibilityOfElementLocated(resultsLocator));
        List<WebElement> items = driver.findElements(resultsLocator);
        for (WebElement item : items) {
            if (item.getText().trim().equalsIgnoreCase(cityName)) {
                wrapper.click(item, driver);
                break;
            }
        }
        return new AdventurePage(driver);
    }

    public HistoryPage clickReservations() {
        WebElement elem = new WebDriverWait(driver, 10)
                .until(ExpectedConditions.elementToBeClickable(reservationsLinkLocator));
        wrapper.click(elem, driver);
        return new HistoryPage(driver);
    }
}
