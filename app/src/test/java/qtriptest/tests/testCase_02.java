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
import qtriptest.pages.AdventurePage;
import qtriptest.pages.HomePage;

public class testCase_02 {

    static WebDriver driver;
    static ExtentTest test;
    String homeUrl = "https://qtrip-qa-web.labs.crio.do/";

    @BeforeTest(alwaysRun = true)
    public void createDriver() throws Exception {
        driver = DriverSingleton.getDriver();
    }

    @Test(dataProvider = "dpMethod", dataProviderClass = DP.class,
          priority = 2,
          description = "Verify that Search and filters work fine",
          groups = {"Search and Filter flow"})
    public void TestCase02(String cityName, String categoryFilter, String durationFilter,
                           String expectedFilteredResults, String expectedUnfilteredResults) throws Exception {

        test = ReportSingleton.getReportInstance().startTest("TestCase02 - " + cityName,
                "Verify that Search and filters work fine");

        int expectedFiltered = (int) Double.parseDouble(expectedFilteredResults);
        int expectedUnfiltered = (int) Double.parseDouble(expectedUnfilteredResults);

        test.log(LogStatus.INFO, "Navigating to home page");
        HomePage homePage = new HomePage(driver);
        homePage.navigateTo(homeUrl);

        test.log(LogStatus.INFO, "Searching for non-existent city: XYZNOTPRESENT");
        homePage.searchCity("XYZNOTPRESENT");
        Assert.assertTrue(homePage.verifyNoSearchResults(), "No-match message not displayed for unknown city");
        test.log(LogStatus.PASS, "No results shown for invalid city");

        test.log(LogStatus.INFO, "Searching for city: " + cityName);
        homePage.searchCity(cityName);
        Assert.assertTrue(homePage.verifyCityInResults(cityName),
                "City '" + cityName + "' not found in autocomplete results");
        test.log(LogStatus.PASS, "City found in autocomplete results");

        test.log(LogStatus.INFO, "Selecting city: " + cityName);
        AdventurePage adventurePage = homePage.selectCity(cityName);
        Assert.assertTrue(adventurePage.isLoaded(), "Adventures page did not load for city: " + cityName);
        test.log(LogStatus.PASS, "Adventures page loaded");

        test.log(LogStatus.INFO, "Applying duration filter: " + durationFilter);
        adventurePage.setDurationFilter(durationFilter);
        int afterDuration = adventurePage.getAdventureCount();
        Assert.assertTrue(afterDuration > 0, "No adventures found after duration filter: " + durationFilter);
        test.log(LogStatus.PASS, "Duration filter applied, count: " + afterDuration);

        test.log(LogStatus.INFO, "Applying category filter: " + categoryFilter);
        adventurePage.setCategoryFilter(categoryFilter);
        int afterBothFilters = adventurePage.getAdventureCount();
        Assert.assertEquals(afterBothFilters, expectedFiltered,
                "Filtered adventure count mismatch after applying both filters");
        test.log(LogStatus.PASS, "Both filters applied, count matches expected: " + expectedFiltered);

        test.log(LogStatus.INFO, "Clearing filters");
        adventurePage.clearDurationFilter();
        adventurePage.clearCategoryFilter();
        int afterClear = adventurePage.getAdventureCount();
        Assert.assertEquals(afterClear, expectedUnfiltered,
                "Unfiltered adventure count mismatch after clearing filters");
        test.log(LogStatus.PASS, "Filters cleared, count matches expected: " + expectedUnfiltered);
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
