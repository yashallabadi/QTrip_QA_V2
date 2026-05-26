package qtriptest.tests;

import com.relevantcodes.extentreports.ExtentTest;
import com.relevantcodes.extentreports.LogStatus;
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

public class testCase_04 {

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
          priority = 4,
          description = "Verify that Booking history can be viewed",
          groups = {"Reliability Flow"})
    public void TestCase04(String newUserName, String password,
                           String dataset1, String dataset2, String dataset3) throws Exception {

        test = ReportSingleton.getReportInstance().startTest("TestCase04 - " + newUserName,
                "Verify that Booking history can be viewed");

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

        String[] datasets = {dataset1, dataset2, dataset3};
        for (int i = 0; i < datasets.length; i++) {
            String[] parts = datasets[i].split(";");
            String city = parts[0].trim();
            String adventureName = parts[1].trim();
            String guestName = parts[2].trim();
            String date = parts[3].trim();
            String count = parts[4].trim();

            test.log(LogStatus.INFO, "Booking " + (i + 1) + ": " + adventureName + " in " + city);
            homePage.navigateTo(homeUrl);
            homePage.searchCity(city);
            AdventurePage adventurePage = homePage.selectCity(city);
            Assert.assertTrue(adventurePage.isLoaded(), "Adventures page did not load for: " + city);

            AdventureDetailsPage detailsPage = adventurePage.clickAdventure(adventureName);
            detailsPage.bookAdventure(guestName, date, count);
            Assert.assertTrue(detailsPage.isBookingSuccessful(),
                    "Booking failed for adventure: " + adventureName);
            test.log(LogStatus.PASS, "Booking " + (i + 1) + " successful");
        }

        test.log(LogStatus.INFO, "Verifying all 3 bookings in history");
        HistoryPage historyPage = new HistoryPage(driver);
        historyPage.navigateTo(historyUrl);
        int bookingCount = historyPage.getBookingCount();
        Assert.assertEquals(bookingCount, 3, "Expected 3 bookings in history but found: " + bookingCount);
        test.log(LogStatus.PASS, "All 3 bookings present in history");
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
