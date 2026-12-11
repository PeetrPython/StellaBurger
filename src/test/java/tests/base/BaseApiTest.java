package tests.base;

import io.restassured.specification.RequestSpecification;

import static io.restassured.RestAssured.given;

public abstract class BaseApiTest {

    private static final String BASE_URI = "https://stellarburgers.education-services.ru";

    protected static RequestSpecification apiRequest() {
        return given().baseUri(BASE_URI);
    }
}
