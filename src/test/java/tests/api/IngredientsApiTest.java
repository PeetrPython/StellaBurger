package tests.api;

import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class IngredientsApiTest {

    private static final String BASE_URI = "https://stellarburgers.education-services.ru";

    private static RequestSpecification apiRequest() {
        return given().baseUri(BASE_URI);
    }

    @Test
    void shouldReturnNonEmptyIngredientsList() {
        apiRequest()
                .accept("application/json")
                .when()
                .get("/api/ingredients")
                .then()
                .statusCode(200)
                .body("success", is(true))
                .body("data.size()", greaterThan(0))
                .body("data._id", everyItem(not(emptyOrNullString())))
                .body("data.name", everyItem(not(emptyOrNullString())))
                .body("data.price", everyItem(instanceOf(Number.class)))
                .body("data.type", everyItem(instanceOf(String.class)));
    }
}


