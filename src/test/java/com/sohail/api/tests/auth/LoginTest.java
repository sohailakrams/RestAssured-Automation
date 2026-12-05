package com.sohail.api.tests.auth;

import static io.restassured.RestAssured.given;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.aventstack.extentreports.ExtentTest;

import com.sohail.api.core.BaseTest;
import com.sohail.api.config.ConfigReader;
import com.sohail.api.constants.EndPoints;
import io.restassured.response.Response;
import com.sohail.api.reporting.ExtentTestManager;

public class LoginTest extends BaseTest {
	private static final String LOGIN_ENDPOINT = EndPoints.LOGIN;
	private static final int SUCCESS_STATUS_CODE = 200;
	private static final long MAX_RESPONSE_TIME_MS =
			ConfigReader.getInt("maxResponseTime") * 1000L;

	@Test(description = "Verify the login endpoint returns a successful response with user data")
	public void verifyLoginEndpoint() {
		Response response = given().when().get(LOGIN_ENDPOINT);
		validateResponse(response);
		logResponse(response);
	}

	private void validateResponse(Response response) {
		// commit
		Assert.assertEquals(
				response.getStatusCode(),
				SUCCESS_STATUS_CODE,
				"Unexpected status code");
		Assert.assertTrue(
				response.getTime() <= MAX_RESPONSE_TIME_MS,
				"Response time exceeded " + (MAX_RESPONSE_TIME_MS / 1000L) + " seconds");
		Assert.assertNotNull(
				response.jsonPath().getString("[0].email"),
				"Email should not be null");
	}

	private void logResponse(Response response) {
		ExtentTest extentTest = ExtentTestManager.getTest();
		if (extentTest == null) {
			return;
		}

		extentTest.info("Endpoint: " + LOGIN_ENDPOINT);
		extentTest.info("Status Code: " + response.getStatusCode());
		extentTest.info("Response Time: " + response.getTime() + " ms");
		extentTest.info("Content Type: " + response.getContentType());
		extentTest.info("Response Size: " + response.getBody().asByteArray().length + " bytes");
	}
}