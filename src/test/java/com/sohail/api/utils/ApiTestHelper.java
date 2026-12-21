package com.sohail.api.utils;

import java.util.Objects;

import org.testng.Assert;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.markuputils.CodeLanguage;
import com.aventstack.extentreports.markuputils.MarkupHelper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.sohail.api.config.ConfigReader;
import com.sohail.api.reporting.ExtentTestManager;

import io.restassured.response.Response;

/**
 * Shared REST Assured validation, Extent logging, and failure-evidence helper.
 *
 * <p>Captures the latest HTTP request/response exchange in a {@link ThreadLocal} so that
 * {@code TestListener.onTestFailure} can automatically attach formatted JSON payloads to
 * Extent Reports when an assertion fails, while keeping passing test logs concise.</p>
 */
public final class ApiTestHelper {

    private static final long MAX_RESPONSE_TIME_MS = ConfigReader.getInt("maxResponseTime") * 1000L;
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper()
            .enable(SerializationFeature.INDENT_OUTPUT);
    private static final ThreadLocal<ApiExchange> LAST_EXCHANGE = new ThreadLocal<>();

    private ApiTestHelper() {
        throw new UnsupportedOperationException("ApiTestHelper is a utility class and cannot be instantiated.");
    }

    /**
     * Records an API call without a request body (e.g., GET or DELETE) for reporting and failure diagnostics.
     */
    public static void recordExchange(String method, String endpoint, Response response) {
        recordExchange(method, endpoint, null, response);
    }

    /**
     * Records an API call and logs response metadata to the active {@link ExtentTest}.
     *
     * @param method         HTTP method name
     * @param endpoint       target endpoint path
     * @param requestPayload optional request POJO/map/JSON string (may be {@code null})
     * @param response       REST Assured {@link Response}
     */
    public static void recordExchange(String method, String endpoint, Object requestPayload, Response response) {
        Objects.requireNonNull(response, "Response must not be null.");
        LAST_EXCHANGE.set(new ApiExchange(method, endpoint, requestPayload, response));

        ExtentTest extentTest = ExtentTestManager.getTest();
        if (extentTest == null) {
            return;
        }

        extentTest.info("HTTP Method: " + method);
        extentTest.info("Endpoint: " + endpoint);
        extentTest.info("Status Code: " + response.getStatusCode());
        extentTest.info("Response Time: " + response.getTime() + " ms");
        extentTest.info("Content-Type: " + response.getContentType());
        extentTest.info("Response Size: " + response.getBody().asByteArray().length + " bytes");
    }

    /**
     * Validates HTTP status code, Content-Type header, and configured SLA response time.
     *
     * @param response           REST Assured {@link Response}
     * @param expectedStatusCode expected HTTP status code
     */
    public static void validateCommonResponse(Response response, int expectedStatusCode) {
        int actualStatusCode = response.getStatusCode();
        Assert.assertEquals(actualStatusCode, expectedStatusCode,
                "Expected HTTP status " + expectedStatusCode + " but received " + actualStatusCode);
        logValidation("Status Code Validated: " + actualStatusCode);

        String contentType = response.getContentType();
        Assert.assertNotNull(contentType, "Response Content-Type header should be present");
        Assert.assertFalse(contentType.isBlank(), "Response Content-Type header should not be blank");
        if (expectedStatusCode < 400) {
            Assert.assertTrue(contentType.toLowerCase().contains("application/json"),
                    "Expected application/json Content-Type, but received: " + contentType);
            logValidation("Content-Type Validated: " + contentType);
        } else {
            logValidation("Error Content-Type Present: " + contentType);
        }

        long responseTimeMs = response.getTime();
        Assert.assertTrue(responseTimeMs <= MAX_RESPONSE_TIME_MS,
                "Response time " + responseTimeMs + " ms exceeded SLA threshold of "
                        + MAX_RESPONSE_TIME_MS + " ms");
        logValidation("Response Time Validated: " + responseTimeMs + " ms (SLA <= "
                + MAX_RESPONSE_TIME_MS + " ms)");
    }

    /**
     * Logs a passed validation message to the current thread's {@link ExtentTest}, if present.
     */
    public static void logValidation(String message) {
        ExtentTest extentTest = ExtentTestManager.getTest();
        if (extentTest != null) {
            extentTest.pass(message);
        }
    }

    /**
     * Attaches formatted request and response payloads for the most recent API call on the
     * current thread to the given {@link ExtentTest} when a test fails, then clears context.
     */
    public static void attachFailureApiEvidence(ExtentTest extentTest) {
        ApiExchange exchange = LAST_EXCHANGE.get();
        if (extentTest == null || exchange == null) {
            clearContext();
            return;
        }

        try {
            extentTest.info("Failed API Call Summary: " + exchange.method() + " " + exchange.endpoint()
                    + " -> HTTP " + exchange.response().getStatusCode());

            if (exchange.requestPayload() != null) {
                String prettyRequest = formatAsJson(exchange.requestPayload());
                extentTest.info("Request Payload:");
                extentTest.info(MarkupHelper.createCodeBlock(prettyRequest, CodeLanguage.JSON));
            }

            String rawBody = exchange.response().getBody() == null ? "" : exchange.response().getBody().asString();
            if (rawBody != null && !rawBody.isBlank()) {
                String contentType = exchange.response().getContentType();
                boolean isJson = contentType != null && contentType.toLowerCase().contains("json");
                extentTest.info("Response Body:");
                if (isJson) {
                    extentTest.info(MarkupHelper.createCodeBlock(prettyPrintJsonString(rawBody), CodeLanguage.JSON));
                } else {
                    extentTest.info(MarkupHelper.createCodeBlock(rawBody));
                }
            } else {
                extentTest.info("Response Body: <empty>");
            }
        } finally {
            clearContext();
        }
    }

    /**
     * Clears the thread-local API exchange context.
     */
    public static void clearContext() {
        LAST_EXCHANGE.remove();
    }

    private static String formatAsJson(Object payload) {
        if (payload instanceof String rawJson) {
            return prettyPrintJsonString(rawJson);
        }
        try {
            return OBJECT_MAPPER.writeValueAsString(payload);
        } catch (JsonProcessingException exception) {
            return String.valueOf(payload);
        }
    }

    private static String prettyPrintJsonString(String rawJson) {
        try {
            Object parsed = OBJECT_MAPPER.readValue(rawJson, Object.class);
            return OBJECT_MAPPER.writeValueAsString(parsed);
        } catch (JsonProcessingException exception) {
            return rawJson;
        }
    }

    private record ApiExchange(String method, String endpoint, Object requestPayload, Response response) {
    }
}
