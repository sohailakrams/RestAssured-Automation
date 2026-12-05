package com.sohail.api.tests.users;

import static io.restassured.RestAssured.given;

import java.util.Map;
import java.util.UUID;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.aventstack.extentreports.ExtentTest;
import com.sohail.api.config.ConfigReader;
import com.sohail.api.constants.EndPoints;
import com.sohail.api.core.BaseTest;
import com.sohail.api.reporting.ExtentTestManager;

import io.restassured.response.Response;

public class UserTest extends BaseTest {
	private static final String USERS_ENDPOINT = EndPoints.USERS;
	private static final String LOGIN_ENDPOINT = EndPoints.LOGIN;
	private static final long MAX_RESPONSE_TIME_MS =
			ConfigReader.getInt("maxResponseTime") * 1000L;

	@Test(description = "Verify the configured login collection returns user records")
	public void getAllUsers() {
		Response response = given().when().get(LOGIN_ENDPOINT);

		Assert.assertEquals(response.getStatusCode(), 200, "Unexpected status code");
		validateResponseTime(response);
		Assert.assertFalse(response.jsonPath().getList("$").isEmpty(),
				"Users response should not be empty");
		Assert.assertNotNull(response.jsonPath().getString("[0].email"),
				"User email should not be null");
		logResponse(response, "GET " + LOGIN_ENDPOINT);
	}

	@Test(description = "Verify create requests to the unavailable users collection are rejected")
	public void createUser() {
		Map<String, Object> user = Map.of(
				"name", "Test User",
				"email", "test." + UUID.randomUUID() + "@example.com");

		Response response = given()
				.header("Content-Type", "application/json")
				.body(user)
				.when()
				.post(USERS_ENDPOINT);

		Assert.assertTrue(response.getStatusCode() == 400 || response.getStatusCode() == 404,
				"Unexpected status code: " + response.getStatusCode());
		validateResponseTime(response);
		logResponse(response, "POST " + USERS_ENDPOINT);
	}

	@Test(description = "Verify update requests to the unavailable users collection are rejected")
	public void updateUser() {
		Map<String, Object> update = Map.of(
				"name", "Updated Test User",
				"email", "updated." + UUID.randomUUID() + "@example.com");

		Response response = given()
				.header("Content-Type", "application/json")
				.body(update)
				.when()
				.put(USERS_ENDPOINT + "/1");

		Assert.assertTrue(response.getStatusCode() == 400 || response.getStatusCode() == 404,
				"Unexpected status code: " + response.getStatusCode());
		validateResponseTime(response);
		logResponse(response, "PUT " + USERS_ENDPOINT + "/1");
	}

	@Test(description = "Verify delete requests to the unavailable users collection are rejected")
	public void deleteUser() {
		Response response = given()
				.when()
				.delete(USERS_ENDPOINT + "/1");

		Assert.assertTrue(response.getStatusCode() == 400 || response.getStatusCode() == 404,
				"Unexpected status code: " + response.getStatusCode());
		validateResponseTime(response);
		logResponse(response, "DELETE " + USERS_ENDPOINT + "/1");
	}

	private void validateResponseTime(Response response) {
		Assert.assertTrue(
				response.getTime() <= MAX_RESPONSE_TIME_MS,
				"Response time exceeded " + (MAX_RESPONSE_TIME_MS / 1000L) + " seconds");
	}

	private void logResponse(Response response, String endpoint) {
		ExtentTest extentTest = ExtentTestManager.getTest();
		if (extentTest == null) {
			return;
		}

		extentTest.info("Endpoint: " + endpoint);
		extentTest.info("Status Code: " + response.getStatusCode());
		extentTest.info("Response Time: " + response.getTime() + " ms");
		extentTest.info("Content Type: " + response.getContentType());
		extentTest.info("Response Size: " + response.getBody().asByteArray().length + " bytes");
	}
}
