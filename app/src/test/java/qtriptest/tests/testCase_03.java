package qtriptest.tests;

import com.relevantcodes.extentreports.ExtentTest;
import com.relevantcodes.extentreports.LogStatus;
import java.util.List;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;
import qtriptest.DP;
import qtriptest.DriverSingleton;
import qtriptest.ReportSingleton;
import qtriptest.SeleniumWrapper;
import qtriptest.pages.AdventureDetailsPage;
import qtriptest.pages.AdventurePage;
import qtriptest.pages.HistoryPage;
import qtriptest.pages.HomePage;
import qtriptest.pages.LoginPage;
import qtriptest.pages.RegisterPage;

public class testCase_03 {

    static WebDriver driver;
    static ExtentTest test;
    String homeUrl = "https://qtrip-qa-web.labs.crio.do/";
    String registerUrl = "https://qtrip-qa-web.labs.crio.do/pages/register/";
    String historyUrl = "https://qtrip-qa-web.labs.crio.do/pages/adventures/reservations/";

    @BeforeTest(alwaysRun = true)
    public void createDriver() throws Exception {
        driver = DriverSingleton.getDriver();
    }

    @Test(dataProvider = "dpMethod", dataProviderClass = DP.class,
          priority = 3,
          description = "Verify that adventure booking and cancellation works fine",
          groups = {"Booking and Cancellation Flow"})
    public void TestCase03(String newUserName, String password, String searchCity,
                           String adventureName, String guestName, String date, String count) throws Exception {

        test = ReportSingleton.getReportInstance().startTest("TestCase03 - " + newUserName,
                "Verify that adventure booking and cancellation works fine");

        test.log(LogStatus.INFO, "Navigating to home page");
        HomePage homePage = new HomePage(driver);
        homePage.navigateTo(homeUrl);

        if (homePage.isLoggedIn()) {
            test.log(LogStatus.INFO, "Logging out existing session");
            homePage.logout();
            homePage.navigateTo(homeUrl);
        }

        test.log(LogStatus.INFO, "Navigating to register page");
        new SeleniumWrapper().navigate(driver, registerUrl);
        RegisterPage registerPage = new RegisterPage(driver);
        Assert.assertTrue(registerPage.isLoaded(), "Registration page did not load");
        test.log(LogStatus.PASS, "Registration page loaded");

        test.log(LogStatus.INFO, "Registering user: " + newUserName);
        registerPage.register(newUserName, password, password);

        LoginPage loginPage = new LoginPage(driver);
        Assert.assertTrue(loginPage.isLoaded(), "Login page did not load after registration");
        test.log(LogStatus.PASS, "Login page loaded after registration");

        test.log(LogStatus.INFO, "Logging in with: " + newUserName);
        boolean loggedIn = loginPage.login(newUserName, password);
        Assert.assertTrue(loggedIn, "Login failed for user: " + newUserName);
        test.log(LogStatus.PASS, "Logged in successfully");

        test.log(LogStatus.INFO, "Searching for city: " + searchCity);
        homePage.navigateTo(homeUrl);
        homePage.searchCity(searchCity);
        AdventurePage adventurePage = homePage.selectCity(searchCity);
        Assert.assertTrue(adventurePage.isLoaded(), "Adventures page did not load for: " + searchCity);
        test.log(LogStatus.PASS, "Adventures page loaded for city: " + searchCity);

        test.log(LogStatus.INFO, "Clicking adventure: " + adventureName);
        AdventureDetailsPage detailsPage = adventurePage.clickAdventure(adventureName);
        detailsPage.bookAdventure(guestName, date, count);
        Assert.assertTrue(detailsPage.isBookingSuccessful(),
                "Booking was not successful for adventure: " + adventureName);
        test.log(LogStatus.PASS, "Adventure booked successfully");

        test.log(LogStatus.INFO, "Navigating to history page");
        HistoryPage historyPage = new HistoryPage(driver);
        historyPage.navigateTo(historyUrl);

        List<String> transactionIds = historyPage.getTransactionIds();
        Assert.assertFalse(transactionIds.isEmpty(), "No booking found in history page");
        String transactionId = transactionIds.get(0);
        test.log(LogStatus.INFO, "Found transaction ID: " + transactionId);

        test.log(LogStatus.INFO, "Cancelling reservation: " + transactionId);
        historyPage.cancelReservation(transactionId);

        driver.navigate().refresh();
        try { Thread.sleep(1500); } catch (InterruptedException ignored) {}
        Assert.assertFalse(historyPage.hasTransactionId(transactionId),
                "Cancelled booking still present in history: " + transactionId);
        test.log(LogStatus.PASS, "Reservation cancelled and removed from history");
    }

    @AfterMethod(alwaysRun = true)
    public void afterMethod(ITestResult result) {
        if (test != null) {
            try {
                String base64 = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);
                String screenshotTag = test.addBase64ScreenShot("data:image/png;base64," + base64);
                if (result.getStatus() == ITestResult.FAILURE) {
                    test.log(LogStatus.FAIL, "Test FAILED: " + result.getThrowable().getMessage() + screenshotTag);
                } else {
                    test.log(LogStatus.PASS, "Test Passed - Final Screenshot: " + screenshotTag);
                }
            } catch (Exception e) {
                if (result.getStatus() == ITestResult.FAILURE) {
                    test.log(LogStatus.FAIL, "Test FAILED: " + result.getThrowable().getMessage());
                }
            }
            ReportSingleton.getReportInstance().endTest(test);
            ReportSingleton.flushReport();
        }
    }
}
