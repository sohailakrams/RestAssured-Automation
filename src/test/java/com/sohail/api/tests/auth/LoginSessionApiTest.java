package com.sohail.api.tests.auth;

import java.util.List;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.sohail.api.constants.EndPoints;
import com.sohail.api.core.BaseTest;
import com.sohail.api.models.LoginSession;
import com.sohail.api.utils.ApiTestHelper;

import io.restassured.response.Response;

public class LoginSessionApiTest extends BaseTest {

    private static final int HTTP_OK = 200;

    @Test(priority = 1, description = "Verify GET /login returns active login sessions with valid schema fields")
    public void getAllLoginSessions() {
        Response response = givenJsonRequest()
                .when()
                .get(EndPoints.LOGIN);

        ApiTestHelper.recordExchange("GET", EndPoints.LOGIN, response);
        ApiTestHelper.validateCommonResponse(response, HTTP_OK);

        List<LoginSession> sessions = response.jsonPath().getList("$", LoginSession.class);
        Assert.assertNotNull(sessions, "Login sessions list should not be null");
        Assert.assertFalse(sessions.isEmpty(), "Login sessions list should not be empty");
        ApiTestHelper.logValidation("Response body contains " + sessions.size() + " login session record(s)");

        LoginSession firstSession = sessions.get(0);
        Assert.assertNotNull(firstSession.getId(), "First session 'id' should not be null");
        Assert.assertFalse(firstSession.getId().isBlank(), "First session 'id' should not be blank");
        Assert.assertNotNull(firstSession.getEmail(), "First session 'email' should not be null");
        Assert.assertTrue(firstSession.getEmail().contains("@"),
                "First session 'email' should be a valid email format, found: " + firstSession.getEmail());
        ApiTestHelper.logValidation("Contract fields validated via LoginSession POJO (id, email format)");
    }
}
