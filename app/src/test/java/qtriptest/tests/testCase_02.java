package qtriptest.tests;

import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.annotations.BeforeTest;
import org.testng.annotations.Test;
import qtriptest.DP;
import qtriptest.DriverSingleton;
import qtriptest.pages.AdventurePage;
import qtriptest.pages.HomePage;

public class testCase_02 {

    static WebDriver driver;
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

        int expectedFiltered = (int) Double.parseDouble(expectedFilteredResults);
        int expectedUnfiltered = (int) Double.parseDouble(expectedUnfilteredResults);

        HomePage homePage = new HomePage(driver);
        homePage.navigateTo(homeUrl);

        // Search for a city that does NOT exist and verify no results
        homePage.searchCity("XYZNOTPRESENT");
        Assert.assertTrue(homePage.verifyNoSearchResults(), "No-match message not displayed for unknown city");

        // Clear search and look for the actual city
        homePage.searchCity(cityName);
        Assert.assertTrue(homePage.verifyCityInResults(cityName),
                "City '" + cityName + "' not found in autocomplete results");

        // Click the city to navigate to adventures page
        AdventurePage adventurePage = homePage.selectCity(cityName);
        Assert.assertTrue(adventurePage.isLoaded(), "Adventures page did not load for city: " + cityName);

        // Apply duration filter and verify results are non-zero
        adventurePage.setDurationFilter(durationFilter);
        int afterDuration = adventurePage.getAdventureCount();
        Assert.assertTrue(afterDuration > 0, "No adventures found after duration filter: " + durationFilter);

        // Apply category filter on top and verify filtered count
        adventurePage.setCategoryFilter(categoryFilter);
        int afterBothFilters = adventurePage.getAdventureCount();
        Assert.assertEquals(afterBothFilters, expectedFiltered,
                "Filtered adventure count mismatch after applying both filters");

        // Clear both filters and verify unfiltered count
        adventurePage.clearDurationFilter();
        adventurePage.clearCategoryFilter();
        int afterClear = adventurePage.getAdventureCount();
        Assert.assertEquals(afterClear, expectedUnfiltered,
                "Unfiltered adventure count mismatch after clearing filters");
    }
}
