package com.sohail.api.tests.auth;

import java.util.UUID;

import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.Test;

import com.sohail.api.constants.EndPoints;
import com.sohail.api.core.BaseTest;
import com.sohail.api.models.LoginSession;
import com.sohail.api.utils.ApiTestHelper;

import io.restassured.response.Response;

public class LoginSessionCrudFlowTest extends BaseTest {

    private static final int HTTP_OK = 200;
    private static final int HTTP_CREATED = 201;
    private static final int HTTP_NOT_FOUND = 404;

    private String createdSessionId;
    private String createdEmail;
    private boolean sessionDeleted;

    @Test(priority = 1, description = "Step 1 (Create): Verify POST /login creates a new login session")
    public void createLoginSession() {
        String createdName = "QA Automation User";
        createdEmail = "qa.user." + UUID.randomUUID().toString().substring(0, 8) + "@example.com";
        LoginSession requestPayload = new LoginSession(createdName, createdEmail);

        Response response = givenJsonRequest()
                .body(requestPayload)
                .when()
                .post(EndPoints.LOGIN);

        ApiTestHelper.recordExchange("POST", EndPoints.LOGIN, requestPayload, response);
        ApiTestHelper.validateCommonResponse(response, HTTP_CREATED);

        LoginSession createdSession = response.as(LoginSession.class);
        createdSessionId = createdSession.getId();
        Assert.assertNotNull(createdSessionId, "Created session 'id' should not be null");
        Assert.assertFalse(createdSessionId.isBlank(), "Created session 'id' should not be blank");
        Assert.assertEquals(createdSession.getName(), createdName,
                "Returned 'name' should match request payload");
        Assert.assertEquals(createdSession.getEmail(), createdEmail,
                "Returned 'email' should match request payload");
        ApiTestHelper.logValidation("Session created with ID: " + createdSessionId + " and payload fields verified");
    }

    @Test(priority = 2,
          dependsOnMethods = "createLoginSession",
          description = "Step 2 (Read): Verify GET /login/{id} retrieves the newly created session")
    public void getCreatedLoginSession() {
        String endpoint = EndPoints.LOGIN + "/" + createdSessionId;

        Response response = givenJsonRequest()
                .when()
                .get(endpoint);

        ApiTestHelper.recordExchange("GET", endpoint, response);
        ApiTestHelper.validateCommonResponse(response, HTTP_OK);

        LoginSession fetchedSession = response.as(LoginSession.class);
        Assert.assertEquals(fetchedSession.getId(), createdSessionId,
                "Retrieved 'id' should match created session ID");
        Assert.assertEquals(fetchedSession.getEmail(), createdEmail,
                "Retrieved 'email' should match created session email");
        ApiTestHelper.logValidation("Persisted session retrieved and verified for ID: " + createdSessionId);
    }

    @Test(priority = 3,
          dependsOnMethods = "getCreatedLoginSession",
          description = "Step 3 (Update): Verify PUT /login/{id} updates session details")
    public void updateLoginSession() {
        String endpoint = EndPoints.LOGIN + "/" + createdSessionId;
        String updatedName = "Updated QA User";
        String updatedEmail = "updated.qa." + UUID.randomUUID().toString().substring(0, 8) + "@example.com";
        LoginSession updatePayload = new LoginSession(updatedName, updatedEmail);

        Response response = givenJsonRequest()
                .body(updatePayload)
                .when()
                .put(endpoint);

        ApiTestHelper.recordExchange("PUT", endpoint, updatePayload, response);
        ApiTestHelper.validateCommonResponse(response, HTTP_OK);

        LoginSession updatedSession = response.as(LoginSession.class);
        Assert.assertEquals(updatedSession.getId(), createdSessionId,
                "Updated 'id' should remain unchanged");
        Assert.assertEquals(updatedSession.getName(), updatedName,
                "Updated 'name' should reflect the PUT payload");
        Assert.assertEquals(updatedSession.getEmail(), updatedEmail,
                "Updated 'email' should reflect the PUT payload");
        ApiTestHelper.logValidation("Session updated and persisted values verified for ID: " + createdSessionId);
    }

    @Test(priority = 4,
          dependsOnMethods = "updateLoginSession",
          description = "Step 4 (Delete): Verify DELETE /login/{id} removes the created session")
    public void deleteLoginSession() {
        String endpoint = EndPoints.LOGIN + "/" + createdSessionId;

        Response response = givenJsonRequest()
                .when()
                .delete(endpoint);

        ApiTestHelper.recordExchange("DELETE", endpoint, response);
        ApiTestHelper.validateCommonResponse(response, HTTP_OK);
        sessionDeleted = true;
        ApiTestHelper.logValidation("Session deleted successfully for ID: " + createdSessionId);
    }

    @Test(priority = 5,
          dependsOnMethods = "deleteLoginSession",
          description = "Step 5 (Negative): Verify GET /login/{id} returns 404 after deletion")
    public void verifyDeletedLoginSessionReturns404() {
        String endpoint = EndPoints.LOGIN + "/" + createdSessionId;

        Response response = givenJsonRequest()
                .when()
                .get(endpoint);

        ApiTestHelper.recordExchange("GET", endpoint, response);
        ApiTestHelper.validateCommonResponse(response, HTTP_NOT_FOUND);
        ApiTestHelper.logValidation("Deletion confirmed: GET " + endpoint + " returned 404 Not Found");
    }

    @AfterClass(alwaysRun = true)
    public void cleanupCreatedSession() {
        if (createdSessionId != null && !createdSessionId.isBlank() && !sessionDeleted) {
            try {
                givenJsonRequest().delete(EndPoints.LOGIN + "/" + createdSessionId);
            } catch (RuntimeException ignored) {
                // Best-effort cleanup so mid-flow failures do not mask the original test result.
            }
        }
    }
}
