package tests.api;

import io.restassured.response.Response;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import tests.base.BaseApiTest;

import java.util.Map;

import static org.hamcrest.Matchers.*;

public class PasswordResetApiTest extends BaseApiTest {

    @Disabled
    @Test
     void shouldRequestPasswordReset() {
        Map<String, String> requestBody = Map.of("email", "test3322@mail.ru");

        Response response = apiRequest()
                .contentType("application/json")
                .body(requestBody)
                .when()
                .post("/api/password-reset");
        response.then()
                .statusCode(200)
                .body("success", is(true))
                .body("message", equalTo("Reset email sent"));
    }
}
