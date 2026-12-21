package com.sohail.api.utils;

import java.io.IOException;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.sohail.api.models.LoginSession;

import io.restassured.response.Response;
import io.restassured.response.ResponseBody;

/**
 * Unit tests verifying {@link ApiTestHelper} failure payload attachment and context cleanup.
 */
public class ApiTestHelperTest {

    @AfterMethod(alwaysRun = true)
    public void cleanupContext() {
        ApiTestHelper.clearContext();
    }

    @Test(description = "Verify ApiTestHelper attaches formatted Request and Response JSON blocks on failure")
    public void attachFailureApiEvidenceEmbedsRequestAndResponseJson() throws IOException {
        Path reportFile = Files.createTempFile("extent-api-evidence-", ".html");
        try {
            ExtentReports extent = new ExtentReports();
            extent.attachReporter(new ExtentSparkReporter(reportFile.toString()));
            ExtentTest extentTest = extent.createTest("API Failure Evidence Verification");

            LoginSession payload = new LoginSession("QA User", "qa.user@example.com");
            String responseJson = "{\"error\":\"Internal Server Error\",\"code\":500}";
            Response mockResponse = createMockResponse(500, "application/json", 120L, responseJson);

            ApiTestHelper.recordExchange("POST", "/login", payload, mockResponse);
            ApiTestHelper.attachFailureApiEvidence(extentTest);
            extent.flush();

            String reportHtml = Files.readString(reportFile, StandardCharsets.UTF_8);
            Assert.assertTrue(reportHtml.contains("Failed API Call Summary: POST /login -> HTTP 500"),
                    "Report should include failed API call summary");
            Assert.assertTrue(reportHtml.contains("qa.user@example.com"),
                    "Report should include serialized request payload JSON");
            Assert.assertTrue(reportHtml.contains("Internal Server Error"),
                    "Report should include response JSON body");
        } finally {
            Files.deleteIfExists(reportFile);
        }
    }

    private Response createMockResponse(int statusCode, String contentType, long timeMs, String bodyText) {
        ResponseBody<?> mockBody = (ResponseBody<?>) Proxy.newProxyInstance(
                ApiTestHelperTest.class.getClassLoader(),
                new Class<?>[] { ResponseBody.class },
                (proxy, method, args) -> switch (method.getName()) {
                    case "asString" -> bodyText;
                    case "asByteArray" -> bodyText.getBytes(StandardCharsets.UTF_8);
                    default -> null;
                });

        return (Response) Proxy.newProxyInstance(
                ApiTestHelperTest.class.getClassLoader(),
                new Class<?>[] { Response.class },
                (proxy, method, args) -> switch (method.getName()) {
                    case "getStatusCode" -> statusCode;
                    case "getContentType" -> contentType;
                    case "getTime" -> timeMs;
                    case "getBody" -> mockBody;
                    default -> null;
                });
    }
}
