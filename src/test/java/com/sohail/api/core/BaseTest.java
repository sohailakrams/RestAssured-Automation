package com.sohail.api.core;

import org.testng.annotations.BeforeClass;

import com.sohail.api.config.ConfigReader;

import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.HttpClientConfig;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

/**
 * Base class for REST Assured API tests providing shared endpoint and HTTP client configuration.
 */
public class BaseTest {

    protected RequestSpecification baseRequestSpec;

    @BeforeClass(alwaysRun = true)
    public void setup() {
        int timeoutMs = ConfigReader.getInt("timeout") * 1000;
        RestAssured.baseURI = ConfigReader.get("baseUrl");
        RestAssured.config = RestAssured.config()
                .httpClient(HttpClientConfig.httpClientConfig()
                        .setParam("http.connection.timeout", timeoutMs)
                        .setParam("http.socket.timeout", timeoutMs));

        baseRequestSpec = new RequestSpecBuilder()
                .setBaseUri(RestAssured.baseURI)
                .setConfig(RestAssured.config)
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .build();
    }

    /**
     * Returns a fresh REST Assured {@link RequestSpecification} pre-configured with
     * the base URI, HTTP timeouts, and JSON headers.
     */
    protected RequestSpecification givenJsonRequest() {
        return RestAssured.given().spec(baseRequestSpec);
    }
}
