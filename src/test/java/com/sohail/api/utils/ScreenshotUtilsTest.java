package com.sohail.api.utils;

import java.io.IOException;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.Optional;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.sohail.api.core.DriverManager;

/**
 * Unit tests verifying {@link ScreenshotUtils} and {@link DriverManager} behavior
 * across both browser-backed and API-only execution contexts.
 */
public class ScreenshotUtilsTest {

    // Minimal 1x1 transparent PNG payload
    private static final byte[] SAMPLE_PNG_BYTES = Base64.getDecoder().decode(
            "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mNk+A8AAQUBAScY42YAAAAASUVORK5CYII=");

    @AfterMethod
    public void cleanupDriver() {
        DriverManager.unload();
    }

    @Test(description = "Verify screenshot is saved to target/screenshots and embedded as Base64 in Extent Report")
    public void attachFailureScreenshotPersistsPngAndEmbedsInReport() throws IOException {
        Path reportFile = Files.createTempFile("extent-screenshot-test-", ".html");
        Path savedScreenshot = null;
        try {
            ExtentReports extent = new ExtentReports();
            extent.attachReporter(new ExtentSparkReporter(reportFile.toString()));
            ExtentTest extentTest = extent.createTest("Failure Screenshot Verification");

            WebDriver mockDriver = createScreenshotCapableDriver(SAMPLE_PNG_BYTES);
            DriverManager.setDriver(mockDriver);

            boolean attached = ScreenshotUtils.attachFailureScreenshot(extentTest, "LoginTest::verifyInvalidLogin");
            extent.flush();

            Assert.assertTrue(attached, "Screenshot should be attached when WebDriver supports TakesScreenshot");
            String reportHtml = Files.readString(reportFile, StandardCharsets.UTF_8);
            String expectedBase64 = Base64.getEncoder().encodeToString(SAMPLE_PNG_BYTES);
            Assert.assertTrue(reportHtml.contains(expectedBase64),
                    "Generated Extent report HTML should contain embedded Base64 screenshot");

            try (var files = Files.list(ScreenshotUtils.getScreenshotDirectory())) {
                Optional<Path> matched = files
                        .filter(path -> path.getFileName().toString().startsWith("LoginTest__verifyInvalidLogin_"))
                        .findFirst();
                Assert.assertTrue(matched.isPresent(), "Screenshot PNG file should exist in target/screenshots");
                savedScreenshot = matched.get();
                Assert.assertEquals(Files.readAllBytes(savedScreenshot), SAMPLE_PNG_BYTES,
                        "Persisted PNG bytes should match WebDriver output");
            }
        } finally {
            Files.deleteIfExists(reportFile);
            if (savedScreenshot != null) {
                Files.deleteIfExists(savedScreenshot);
            }
        }
    }

    @Test(description = "Verify screenshot capture skips gracefully when no WebDriver is bound (API-only test)")
    public void attachFailureScreenshotSkipsGracefullyWhenNoDriverActive() throws IOException {
        Path reportFile = Files.createTempFile("extent-api-only-test-", ".html");
        try {
            ExtentReports extent = new ExtentReports();
            extent.attachReporter(new ExtentSparkReporter(reportFile.toString()));
            ExtentTest extentTest = extent.createTest("API Only Failure Verification");

            DriverManager.unload();
            boolean attached = ScreenshotUtils.attachFailureScreenshot(extentTest, "ApiTest_getUsers");
            extent.flush();

            Assert.assertFalse(attached, "Should return false when no WebDriver is active");
            String reportHtml = Files.readString(reportFile, StandardCharsets.UTF_8);
            Assert.assertTrue(reportHtml.contains("No active WebDriver session found"),
                    "Report should note that browser screenshot was skipped for API-only test");
        } finally {
            Files.deleteIfExists(reportFile);
        }
    }

    private WebDriver createScreenshotCapableDriver(byte[] pngBytes) {
        return (WebDriver) Proxy.newProxyInstance(
                ScreenshotUtilsTest.class.getClassLoader(),
                new Class<?>[] { WebDriver.class, TakesScreenshot.class },
                (proxy, method, args) -> {
                    if ("getScreenshotAs".equals(method.getName()) && args != null && args.length == 1) {
                        OutputType<?> outputType = (OutputType<?>) args[0];
                        if (OutputType.BYTES.equals(outputType)) {
                            return pngBytes;
                        }
                        if (OutputType.BASE64.equals(outputType)) {
                            return Base64.getEncoder().encodeToString(pngBytes);
                        }
                    }
                    return null;
                });
    }
}
