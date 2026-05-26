package qtriptest.pages;

import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import qtriptest.SeleniumWrapper;

public class AdventurePage {
    WebDriver driver;
    SeleniumWrapper wrapper = new SeleniumWrapper();

    By adventureCardsLocator = By.cssSelector("#data a[href*='detail']");
    By durationSelectLocator = By.id("duration-select");
    By categorySelectLocator = By.id("category-select");

    public AdventurePage(WebDriver driver) {
        this.driver = driver;
    }

    public boolean isLoaded() {
        try {
            new WebDriverWait(driver, 10)
                    .until(ExpectedConditions.visibilityOfElementLocated(By.id("data")));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public int getAdventureCount() {
        try { Thread.sleep(1000); } catch (InterruptedException ignored) {}
        List<WebElement> cards = driver.findElements(adventureCardsLocator);
        return (int) cards.stream().filter(WebElement::isDisplayed).count();
    }

    public void setDurationFilter(String duration) {
        WebElement select = new WebDriverWait(driver, 10)
                .until(ExpectedConditions.visibilityOfElementLocated(durationSelectLocator));
        new Select(select).selectByVisibleText(duration);
        try { Thread.sleep(1000); } catch (InterruptedException ignored) {}
    }

    public void setCategoryFilter(String category) {
        WebElement select = new WebDriverWait(driver, 10)
                .until(ExpectedConditions.visibilityOfElementLocated(categorySelectLocator));
        new Select(select).selectByVisibleText(category);
        try { Thread.sleep(1000); } catch (InterruptedException ignored) {}
    }

    public void clearDurationFilter() {
        WebElement btn = wrapper.findElementWithRetry(driver,
                By.xpath("//*[contains(@onclick,'clearDuration')]"), 3);
        if (btn != null) {
            wrapper.click(btn, driver);
        } else {
            new Select(driver.findElement(durationSelectLocator)).selectByIndex(0);
        }
        try { Thread.sleep(1000); } catch (InterruptedException ignored) {}
    }

    public void clearCategoryFilter() {
        WebElement btn = wrapper.findElementWithRetry(driver,
                By.xpath("//*[contains(@onclick,'clearCategory')]"), 3);
        if (btn != null) {
            wrapper.click(btn, driver);
        } else {
            new Select(driver.findElement(categorySelectLocator)).selectByIndex(0);
        }
        try { Thread.sleep(1000); } catch (InterruptedException ignored) {}
    }

    public AdventureDetailsPage clickAdventure(String adventureName) {
        new WebDriverWait(driver, 10)
                .until(ExpectedConditions.visibilityOfElementLocated(By.id("data")));
        WebElement adventure = new WebDriverWait(driver, 10)
                .until(ExpectedConditions.elementToBeClickable(
                        By.xpath("//*[@id='data']//*[contains(text(),'" + adventureName + "')]/ancestor::a[1]")));
        wrapper.click(adventure, driver);
        return new AdventureDetailsPage(driver);
    }
}
