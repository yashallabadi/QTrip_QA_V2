package qtriptest;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class SeleniumWrapper {

    public boolean click(WebElement elementToClick, WebDriver driver) {
        try {
            if (elementToClick == null) return false;
            ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true)", elementToClick);
            new WebDriverWait(driver, 5).until(ExpectedConditions.elementToBeClickable(elementToClick));
            elementToClick.click();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean sendKeys(WebElement inputBox, String keysToSend) {
        try {
            if (inputBox == null) return false;
            inputBox.clear();
            inputBox.sendKeys(keysToSend);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean navigate(WebDriver driver, String url) {
        try {
            if (!driver.getCurrentUrl().equals(url)) {
                driver.get(url);
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public WebElement findElementWithRetry(WebDriver driver, By by, int retryCount) {
        for (int i = 0; i <= retryCount; i++) {
            try {
                return driver.findElement(by);
            } catch (Exception e) {
                if (i == retryCount) return null;
                try { Thread.sleep(1000); } catch (InterruptedException ignored) {}
            }
        }
        return null;
    }
}
