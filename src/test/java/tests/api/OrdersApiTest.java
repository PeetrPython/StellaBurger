package tests.api;

import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;
import tests.base.AuthenticatedApiTest;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class OrdersApiTest extends AuthenticatedApiTest {

    @Test
    void shouldCreateOrderForAuthenticatedUser() {
        Response ingredientsResponse = apiRequest()
                .when()
                .get("/api/ingredients");

        JsonPath jsonPath = ingredientsResponse.then()
                .statusCode(200)
                .body("success", is(true))
                .body("data.size()", greaterThan(0))
                .extract()
                .jsonPath();

        String mainId = jsonPath
                .getString("data.find { it.type == 'main' }._id");
        String bunId = jsonPath
                .getString("data.find { it.type == 'bun' }._id");

        assertNotNull(bunId, "В каталоге не найдена булка");
        assertFalse(bunId.isBlank(), "ID булки пустой");
        assertNotNull(mainId,"В каталоге не найдена начинка");
        assertFalse(mainId.isBlank(), "ID начинки пустая");

        List<String> ingredients = new ArrayList<>();
        ingredients.add(bunId);
        ingredients.add(mainId);
        Map<String, List<String>> newBurger = Map.of("ingredients", ingredients);

        Response createOrder = apiRequest()
                .contentType("application/json")
                .header("Authorization", accessToken())
                .body(newBurger)
                .when()
                .post("/api/orders");
        createOrder.then()
                .statusCode(200)
                .body("success", is(true))
                .body("order.number", greaterThan(0));
    }

    @Test
    void shouldRejectOrderWithEmptyIngredients() {
        Map<String, List<String>> requestBody = Map.of("ingredients", List.of());

        Response createOrder = apiRequest()
                .contentType("application/json")
                .header("Authorization", accessToken())
                .body(requestBody)
                .when()
                .post("/api/orders");
        createOrder.then()
                .statusCode(400)
                .body("success", is(false))
                .body("message", equalTo("Ingredient ids must be provided"));
    }

    @Test void shouldRejectOrderWithNullIngredients() {
        Map<String, List<String>> requestBody = new HashMap<>();
        requestBody.put("ingredients", null);

        Response createOrder = apiRequest()
                .contentType("application/json")
                .header("Authorization", accessToken())
                .body(requestBody)
                .when()
                .post("/api/orders");
        createOrder.then()
                .statusCode(400)
                .body("success", is(false))
                .body("message", equalTo("Ingredient ids must be provided"));
    }

    @Test
    void shouldReturn500ForInvalidIngredientId() {
        Map<String, List<String>> requestBody = Map.of("ingredients", List.of("test", "test"));

        Response createOrder = apiRequest()
                .contentType("application/json")
                .header("Authorization", accessToken())
                .body(requestBody)
                .when()
                .post("/api/orders");
        createOrder.then()
                .statusCode(500);
    }
}

