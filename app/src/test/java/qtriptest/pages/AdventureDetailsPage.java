package qtriptest.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class AdventureDetailsPage {
    WebDriver driver;

    By nameInputLocator = By.xpath("//input[@type='text'][@name='name']");
    By dateInputLocator = By.xpath("//input[@type='date'][@name='date']");
    By personInputLocator = By.xpath("//input[@type='number'][@name='person']");
    By reserveButtonLocator = By.cssSelector("button.reserve-button");
    By successBannerLocator = By.id("reserved-banner");

    public AdventureDetailsPage(WebDriver driver) {
        this.driver = driver;
    }

    public boolean bookAdventure(String guestName, String date, String count) {
        try {
            WebElement nameInput = new WebDriverWait(driver, 10)
                    .until(ExpectedConditions.visibilityOfElementLocated(nameInputLocator));
            nameInput.clear();
            nameInput.sendKeys(guestName);

            WebElement dateInput = driver.findElement(dateInputLocator);
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].value = arguments[1]", dateInput, convertDate(date));

            WebElement personInput = driver.findElement(personInputLocator);
            personInput.clear();
            personInput.sendKeys(count);

            WebElement reserveBtn = new WebDriverWait(driver, 10)
                    .until(ExpectedConditions.elementToBeClickable(reserveButtonLocator));
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true)", reserveBtn);
            reserveBtn.click();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isBookingSuccessful() {
        try {
            new WebDriverWait(driver, 10)
                    .until(ExpectedConditions.visibilityOfElementLocated(successBannerLocator));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private String convertDate(String ddmmyyyy) {
        String[] parts = ddmmyyyy.split("-");
        return parts[2] + "-" + parts[1] + "-" + parts[0];
    }
}
