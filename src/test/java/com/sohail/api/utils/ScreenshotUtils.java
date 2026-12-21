package com.sohail.api.utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.Optional;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.aventstack.extentreports.model.Media;
import com.sohail.api.core.DriverManager;

/**
 * Utility class for capturing failure screenshots and attaching them to Extent Reports.
 *
 * <p>Screenshots are captured as PNG bytes in a single WebDriver call, persisted under
 * {@code target/screenshots/} for CI artifact archival, and embedded as Base64 media
 * inside the Extent Spark HTML report so the report remains self-contained in offline mode.</p>
 */
public final class ScreenshotUtils {

    private static final Path SCREENSHOT_DIR = Paths.get(System.getProperty("user.dir"), "target", "screenshots");
    private static final DateTimeFormatter TIMESTAMP_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");
    private static final String PNG_EXTENSION = ".png";
    private static final int MAX_FILE_NAME_LENGTH = 100;

    private ScreenshotUtils() {
        throw new UnsupportedOperationException("ScreenshotUtils is a utility class and cannot be instantiated.");
    }

    /**
     * Captures a screenshot from the thread-local {@link DriverManager} session and attaches
     * it to the given {@link ExtentTest}. Safely skips when no {@link WebDriver} is active
     * (for example, in pure REST Assured API tests).
     *
     * @param extentTest active ExtentTest instance for the failing test
     * @param testName   logical test name used for the saved PNG file and report label
     * @return {@code true} if a screenshot was captured and attached; {@code false} otherwise
     */
    public static boolean attachFailureScreenshot(ExtentTest extentTest, String testName) {
        return attachFailureScreenshot(extentTest, DriverManager.getDriver(), testName);
    }

    /**
     * Captures a screenshot from the supplied {@link WebDriver}, saves it under
     * {@code target/screenshots/}, and embeds it into the given {@link ExtentTest}.
     *
     * @param extentTest active ExtentTest instance for the failing test
     * @param driver     active WebDriver instance (may be {@code null} for API-only tests)
     * @param testName   logical test name used for the saved PNG file and report label
     * @return {@code true} if a screenshot was captured and attached; {@code false} otherwise
     */
    public static boolean attachFailureScreenshot(ExtentTest extentTest, WebDriver driver, String testName) {
        if (extentTest == null) {
            return false;
        }
        if (driver == null) {
            extentTest.info("No active WebDriver session found; browser screenshot skipped.");
            return false;
        }
        if (!(driver instanceof TakesScreenshot screenshotDriver)) {
            extentTest.warning("Active WebDriver does not support TakesScreenshot: " + driver.getClass().getName());
            return false;
        }

        try {
            byte[] pngBytes = screenshotDriver.getScreenshotAs(OutputType.BYTES);
            if (pngBytes == null || pngBytes.length == 0) {
                extentTest.warning("WebDriver returned an empty screenshot payload.");
                return false;
            }

            Path savedPath = writeScreenshotFile(pngBytes, testName);
            String base64Screenshot = Base64.getEncoder().encodeToString(pngBytes);
            String label = sanitizeLabel(testName);

            Media media = MediaEntityBuilder
                    .createScreenCaptureFromBase64String(base64Screenshot, "Failure Screenshot: " + label)
                    .build();

            Path relativePath = Paths.get(System.getProperty("user.dir")).relativize(savedPath);
            extentTest.fail("Failure screenshot saved to: " + relativePath.toString().replace('\\', '/'), media);
            return true;
        } catch (WebDriverException | IOException exception) {
            extentTest.warning("Failed to capture failure screenshot: " + exception.getMessage());
            return false;
        }
    }

    /**
     * Captures a screenshot from the supplied {@link WebDriver} and writes it to
     * {@code target/screenshots/<sanitizedTestName>_<timestamp>.png}.
     *
     * @param driver   active WebDriver implementing {@link TakesScreenshot}
     * @param testName test identifier used as the filename prefix
     * @return {@link Optional} containing the saved screenshot {@link Path}, or empty if unavailable
     */
    public static Optional<Path> captureToFile(WebDriver driver, String testName) {
        if (!(driver instanceof TakesScreenshot screenshotDriver)) {
            return Optional.empty();
        }
        try {
            byte[] pngBytes = screenshotDriver.getScreenshotAs(OutputType.BYTES);
            if (pngBytes == null || pngBytes.length == 0) {
                return Optional.empty();
            }
            return Optional.of(writeScreenshotFile(pngBytes, testName));
        } catch (WebDriverException | IOException exception) {
            return Optional.empty();
        }
    }

    /**
     * Captures a Base64-encoded PNG screenshot from the supplied {@link WebDriver}.
     *
     * @param driver active WebDriver implementing {@link TakesScreenshot}
     * @return {@link Optional} containing the Base64 string, or empty if unavailable
     */
    public static Optional<String> captureAsBase64(WebDriver driver) {
        if (!(driver instanceof TakesScreenshot screenshotDriver)) {
            return Optional.empty();
        }
        try {
            String base64 = screenshotDriver.getScreenshotAs(OutputType.BASE64);
            return (base64 == null || base64.isBlank()) ? Optional.empty() : Optional.of(base64);
        } catch (WebDriverException exception) {
            return Optional.empty();
        }
    }

    /**
     * Returns the directory path where failure screenshots are persisted.
     */
    public static Path getScreenshotDirectory() {
        return SCREENSHOT_DIR;
    }

    private static Path writeScreenshotFile(byte[] pngBytes, String testName) throws IOException {
        Files.createDirectories(SCREENSHOT_DIR);
        String timestamp = LocalDateTime.now().format(TIMESTAMP_FORMATTER);
        String fileName = sanitizeFileName(testName) + "_" + timestamp + PNG_EXTENSION;
        Path destination = SCREENSHOT_DIR.resolve(fileName);
        return Files.write(destination, pngBytes);
    }

    static String sanitizeFileName(String rawName) {
        if (rawName == null || rawName.isBlank()) {
            return "failure_screenshot";
        }
        String sanitized = rawName.trim().replaceAll("[^a-zA-Z0-9._-]", "_");
        if (sanitized.length() > MAX_FILE_NAME_LENGTH) {
            return sanitized.substring(0, MAX_FILE_NAME_LENGTH);
        }
        return sanitized;
    }

    private static String sanitizeLabel(String testName) {
        return (testName == null || testName.isBlank()) ? "Failed Test" : testName.trim();
    }
}
