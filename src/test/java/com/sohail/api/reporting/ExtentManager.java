package com.sohail.api.reporting;
import java.nio.file.Files;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

public class ExtentManager {
	private static ExtentReports extent;

	public static synchronized ExtentReports getInstance() {
		if (extent == null) {
			// Path reportPath = Paths.get(System.getProperty("user.dir"), "target", "AutomationReport.html");
			Path reportPath = Paths.get(
    System.getProperty("user.dir"),
    "reports",
    "restassured",
    "AutomationReport.html"
);

try {
    Files.createDirectories(reportPath.getParent());
} catch (IOException e) {
    throw new IllegalStateException(
        "Unable to create Extent Report directory: " + reportPath.getParent(), e
    );
}
			ExtentSparkReporter spark = new ExtentSparkReporter(reportPath.toString());
			spark.config().setDocumentTitle("REST Assured API Test Report");
			spark.config().setReportName("API Automation Results");
			spark.config().setTheme(Theme.DARK);
			spark.config().setOfflineMode(true);
			spark.config().setTimeStampFormat("MMM dd, yyyy hh:mm:ss a");

			extent = new ExtentReports();
			extent.attachReporter(spark);
			extent.setSystemInfo("Framework", "REST Assured");
			extent.setSystemInfo("Test runner", "TestNG");
			extent.setSystemInfo("Environment", System.getProperty("environment", "QA"));
			extent.setSystemInfo("Java version", System.getProperty("java.version"));
			extent.setSystemInfo("Operating system", System.getProperty("os.name"));
		}
		return extent;
	}
}
