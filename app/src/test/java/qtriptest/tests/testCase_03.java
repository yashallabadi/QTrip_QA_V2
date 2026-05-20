package qtriptest.tests;

import java.util.List;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;
import qtriptest.DP;
import qtriptest.DriverSingleton;
import qtriptest.pages.AdventureDetailsPage;
import qtriptest.pages.AdventurePage;
import qtriptest.pages.HistoryPage;
import qtriptest.pages.HomePage;
import qtriptest.pages.LoginPage;
import qtriptest.pages.RegisterPage;

public class testCase_03 {

    static WebDriver driver;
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

        HomePage homePage = new HomePage(driver);
        homePage.navigateTo(homeUrl);

        // Logout if currently logged in from a previous iteration
        if (homePage.isLoggedIn()) {
            homePage.logout();
            homePage.navigateTo(homeUrl);
        }

        // Navigate directly to register page to avoid nav-link timing issues
        driver.get(registerUrl);
        RegisterPage registerPage = new RegisterPage(driver);
        Assert.assertTrue(registerPage.isLoaded(), "Registration page did not load");
        registerPage.register(newUserName, password, password);

        // Login with newly registered credentials
        LoginPage loginPage = new LoginPage(driver);
        Assert.assertTrue(loginPage.isLoaded(), "Login page did not load after registration");
        boolean loggedIn = loginPage.login(newUserName, password);
        Assert.assertTrue(loggedIn, "Login failed for user: " + newUserName);

        // Search for city and navigate to adventures
        homePage.navigateTo(homeUrl);
        homePage.searchCity(searchCity);
        AdventurePage adventurePage = homePage.selectCity(searchCity);
        Assert.assertTrue(adventurePage.isLoaded(), "Adventures page did not load for: " + searchCity);

        // Click the adventure and book it
        AdventureDetailsPage detailsPage = adventurePage.clickAdventure(adventureName);
        detailsPage.bookAdventure(guestName, date, count);
        Assert.assertTrue(detailsPage.isBookingSuccessful(),
                "Booking was not successful for adventure: " + adventureName);

        // Navigate to history/reservations page
        HistoryPage historyPage = new HistoryPage(driver);
        historyPage.navigateTo(historyUrl);

        // Note the transaction ID from the first booking row
        List<String> transactionIds = historyPage.getTransactionIds();
        Assert.assertFalse(transactionIds.isEmpty(), "No booking found in history page");
        String transactionId = transactionIds.get(0);

        // Cancel the reservation
        historyPage.cancelReservation(transactionId);

        // Refresh and verify the booking is removed
        driver.navigate().refresh();
        try { Thread.sleep(1500); } catch (InterruptedException ignored) {}
        Assert.assertFalse(historyPage.hasTransactionId(transactionId),
                "Cancelled booking still present in history: " + transactionId);
    }
}
