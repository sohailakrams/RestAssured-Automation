package base;

import org.testng.annotations.BeforeClass;

import io.restassured.RestAssured;
import config.ConfigReader;
public class BaseTest {
	@BeforeClass
	public void setup() {

	//	RestAssured.baseURI = "https://6af7d0f49bdd097c326e6169.mockapi.io/api/v1";
		
		RestAssured.baseURI = ConfigReader.get("baseUrl");

	}
}
