package com.sohail.api.core;

import org.testng.annotations.BeforeClass;

import io.restassured.RestAssured;
import com.sohail.api.config.ConfigReader;
public class BaseTest {
	@BeforeClass
	public void setup() {
		RestAssured.baseURI = ConfigReader.get("baseUrl");
		RestAssured.config = RestAssured.config()
				.httpClient(io.restassured.config.HttpClientConfig.httpClientConfig()
						.setParam("http.connection.timeout", ConfigReader.getInt("timeout") * 1000)
						.setParam("http.socket.timeout", ConfigReader.getInt("timeout") * 1000));
	}
}
