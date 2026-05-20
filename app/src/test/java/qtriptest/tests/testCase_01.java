package qtriptest.tests;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import java.net.URL;
import java.util.concurrent.TimeUnit;
import qtriptest.DP;
import qtriptest.pages.HomePage;
import qtriptest.pages.LoginPage;
import qtriptest.pages.RegisterPage;

public class testCase_01 {

    WebDriver driver;
    String homeUrl = "https://qtrip-qa-web.labs.crio.do/";

    @BeforeMethod
    public void setup() throws Exception {
        DesiredCapabilities capabilities = new DesiredCapabilities();
        capabilities.setBrowserName("chrome");
        driver = new RemoteWebDriver(new URL("http://localhost:8082/wd/hub"), capabilities);
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(5, TimeUnit.SECONDS);
    }

    @Test(dataProvider = "dpMethod", dataProviderClass = DP.class)
    public void TestCase01(String email, String password) throws Exception {
        // Step 1: Navigate to Home Page
        HomePage homePage = new HomePage(driver);
        homePage.navigateTo(homeUrl);

        // Step 2: Click on the Register Page
        RegisterPage registerPage = homePage.clickRegister();

        // Step 3: Verify that registration page is displayed
        Assert.assertTrue(registerPage.isLoaded(), "Registration page was not displayed");

        // Step 4 & 5: Enter credentials and click Register Now
        // register() navigates to login page (directly if redirect doesn't occur)
        registerPage.register(email, password, password);

        // Step 6: Verify that User is Navigated to Login Page
        LoginPage loginPage = new LoginPage(driver);
        Assert.assertTrue(loginPage.isLoaded(), "Login page was not displayed after registration");

        // Step 7 & 8: Enter credentials, login, verify logged in
        boolean loggedIn = loginPage.login(email, password);
        Assert.assertTrue(loggedIn, "User login failed");

        // Step 9 & 10: Click Logout, verify logged out
        boolean loggedOut = loginPage.logout();
        Assert.assertTrue(loggedOut, "User logout failed");
    }

    @AfterMethod
    public void teardown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
