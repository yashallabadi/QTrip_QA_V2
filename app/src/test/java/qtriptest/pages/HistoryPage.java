package qtriptest.pages;

import java.util.ArrayList;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class HistoryPage {
    WebDriver driver;

    By tableBodyLocator = By.id("reservation-table");
    By tableRowsLocator = By.xpath("//tbody[@id='reservation-table']/tr");

    public HistoryPage(WebDriver driver) {
        this.driver = driver;
    }

    public void navigateTo(String url) {
        driver.get(url);
        try { Thread.sleep(1500); } catch (InterruptedException ignored) {}
    }

    public List<String> getTransactionIds() {
        List<String> ids = new ArrayList<>();
        try {
            new WebDriverWait(driver, 10)
                    .until(ExpectedConditions.visibilityOfElementLocated(tableBodyLocator));
            List<WebElement> rows = driver.findElements(tableRowsLocator);
            for (WebElement row : rows) {
                List<WebElement> cells = row.findElements(By.tagName("td"));
                if (!cells.isEmpty()) {
                    ids.add(cells.get(0).getText().trim());
                }
            }
        } catch (Exception e) {
            // table might be empty
        }
        return ids;
    }

    public void cancelReservation(String transactionId) {
        try {
            WebElement row = driver.findElement(By.xpath(
                    "//tbody[@id='reservation-table']/tr[td[1][contains(text(),'" + transactionId + "')]]"));
            WebElement cancelBtn = row.findElement(
                    By.xpath(".//button[contains(@class,'cancel') or contains(text(),'Cancel') or contains(@class,'btn-danger')]"));
            cancelBtn.click();
            try { Thread.sleep(500); } catch (InterruptedException ignored) {}
            try {
                driver.switchTo().alert().accept();
            } catch (Exception e) {
                try {
                    driver.findElement(By.xpath(
                            "//button[contains(text(),'Yes') or contains(text(),'Confirm') or contains(text(),'OK')]")).click();
                } catch (Exception ignored) {}
            }
        } catch (Exception e) {
            // fallback: click first cancel button
            try {
                WebElement btn = driver.findElement(By.xpath(
                        "//tbody[@id='reservation-table']/tr/td[last()]//button"));
                btn.click();
                try { Thread.sleep(500); } catch (InterruptedException ignored) {}
                try { driver.switchTo().alert().accept(); } catch (Exception ignored) {}
            } catch (Exception ignored) {}
        }
    }

    public boolean hasTransactionId(String transactionId) {
        List<WebElement> rows = driver.findElements(tableRowsLocator);
        for (WebElement row : rows) {
            List<WebElement> cells = row.findElements(By.tagName("td"));
            if (!cells.isEmpty() && cells.get(0).getText().trim().contains(transactionId)) {
                return true;
            }
        }
        return false;
    }

    public int getBookingCount() {
        try {
            new WebDriverWait(driver, 10)
                    .until(ExpectedConditions.visibilityOfElementLocated(tableBodyLocator));
        } catch (Exception ignored) {}
        return driver.findElements(tableRowsLocator).size();
    }
}
