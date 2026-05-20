package qtriptest.tests;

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

public class testCase_04 {

    static WebDriver driver;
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

        // Make 3 bookings from the 3 datasets
        String[] datasets = {dataset1, dataset2, dataset3};
        for (String dataset : datasets) {
            String[] parts = dataset.split(";");
            String city = parts[0].trim();
            String adventureName = parts[1].trim();
            String guestName = parts[2].trim();
            String date = parts[3].trim();
            String count = parts[4].trim();

            homePage.navigateTo(homeUrl);
            homePage.searchCity(city);
            AdventurePage adventurePage = homePage.selectCity(city);
            Assert.assertTrue(adventurePage.isLoaded(), "Adventures page did not load for: " + city);

            AdventureDetailsPage detailsPage = adventurePage.clickAdventure(adventureName);
            detailsPage.bookAdventure(guestName, date, count);
            Assert.assertTrue(detailsPage.isBookingSuccessful(),
                    "Booking failed for adventure: " + adventureName);
        }

        // Navigate to history and verify all 3 bookings are present
        HistoryPage historyPage = new HistoryPage(driver);
        historyPage.navigateTo(historyUrl);
        int bookingCount = historyPage.getBookingCount();
        Assert.assertEquals(bookingCount, 3, "Expected 3 bookings in history but found: " + bookingCount);
    }
}
