package qtriptest.tests;

import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;
import qtriptest.DP;
import qtriptest.DriverSingleton;
import qtriptest.pages.HomePage;
import qtriptest.pages.LoginPage;
import qtriptest.pages.RegisterPage;

public class testCase_01 {

    static WebDriver driver;
    String homeUrl = "https://qtrip-qa-web.labs.crio.do/";

    @BeforeTest(alwaysRun = true)
    public void createDriver() throws Exception {
        driver = DriverSingleton.getDriver();
    }

    @Test(dataProvider = "dpMethod", dataProviderClass = DP.class,
          priority = 1,
          description = "Verify user registration - login - logout",
          groups = {"Login Flow"})
    public void TestCase01(String email, String password) throws Exception {
        HomePage homePage = new HomePage(driver);
        homePage.navigateTo(homeUrl);

        RegisterPage registerPage = homePage.clickRegister();
        Assert.assertTrue(registerPage.isLoaded(), "Registration page was not displayed");

        registerPage.register(email, password, password);

        LoginPage loginPage = new LoginPage(driver);
        Assert.assertTrue(loginPage.isLoaded(), "Login page was not displayed after registration");

        boolean loggedIn = loginPage.login(email, password);
        Assert.assertTrue(loggedIn, "User login failed");

        boolean loggedOut = loginPage.logout();
        Assert.assertTrue(loggedOut, "User logout failed");
    }

    @AfterSuite(alwaysRun = true)
    public void teardown() {
        DriverSingleton.closeDriver();
    }
}
