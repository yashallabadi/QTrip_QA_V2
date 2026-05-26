package qtriptest;

import com.relevantcodes.extentreports.ExtentReports;
import com.relevantcodes.extentreports.ExtentTest;
import java.io.File;

public class ReportSingleton {
    private static ExtentReports extentReport;
    private static ExtentTest testReport;

    public static ExtentReports getReportInstance() {
        if (extentReport == null) {
            new File("test-output").mkdirs();
            extentReport = new ExtentReports("test-output/ExtentReport.html", true);
            File configFile = new File("extent_customization_configs.xml");
            if (configFile.exists()) {
                extentReport.loadConfig(configFile);
            }
        }
        return extentReport;
    }

    public static ExtentTest getTest() {
        return testReport;
    }

    public static void setTest(ExtentTest test) {
        testReport = test;
    }

    public static void flushReport() {
        if (extentReport != null) {
            extentReport.flush();
        }
    }
}
