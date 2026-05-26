package qtriptest.tests;

import com.relevantcodes.extentreports.ExtentTest;
import com.relevantcodes.extentreports.LogStatus;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;
import qtriptest.DP;
import qtriptest.DriverSingleton;
import qtriptest.ReportSingleton;
import qtriptest.pages.HomePage;
import qtriptest.pages.LoginPage;
import qtriptest.pages.RegisterPage;

public class testCase_01 {

    static WebDriver driver;
    static ExtentTest test;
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
        test = ReportSingleton.getReportInstance().startTest("TestCase01 - " + email,
                "Verify user registration - login - logout");

        test.log(LogStatus.INFO, "Navigating to home page");
        HomePage homePage = new HomePage(driver);
        homePage.navigateTo(homeUrl);

        test.log(LogStatus.INFO, "Clicking Register link");
        RegisterPage registerPage = homePage.clickRegister();
        Assert.assertTrue(registerPage.isLoaded(), "Registration page was not displayed");
        test.log(LogStatus.PASS, "Registration page loaded successfully");

        test.log(LogStatus.INFO, "Registering user: " + email);
        registerPage.register(email, password, password);

        LoginPage loginPage = new LoginPage(driver);
        Assert.assertTrue(loginPage.isLoaded(), "Login page was not displayed after registration");
        test.log(LogStatus.PASS, "Login page loaded after registration");

        test.log(LogStatus.INFO, "Logging in with: " + email);
        boolean loggedIn = loginPage.login(email, password);
        Assert.assertTrue(loggedIn, "User login failed");
        test.log(LogStatus.PASS, "User logged in successfully");

        test.log(LogStatus.INFO, "Logging out");
        boolean loggedOut = loginPage.logout();
        Assert.assertTrue(loggedOut, "User logout failed");
        test.log(LogStatus.PASS, "User logged out successfully");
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

    @AfterSuite(alwaysRun = true)
    public void teardown() {
        ReportSingleton.flushReport();
        DriverSingleton.closeDriver();
    }
}
