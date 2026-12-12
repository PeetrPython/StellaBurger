package tests.api;

import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class RegisterApiTest {

    private static final String BASE_URI = "https://stellarburgers.education-services.ru";

    private static RequestSpecification apiRequest() {
        return given().baseUri(BASE_URI);
    }

    private void deleteUser(String accessToken) {
        apiRequest().header("Authorization", accessToken)
                .when()
                .delete("/api/auth/user")
                .then()
                .statusCode(202);
    }

    @Test
    @DisplayName("Успешная регистрация нового пользователя")
    void shouldRegisterNewUser() {
        String accessToken = null;
        String requestedEmail = "qa-" + UUID.randomUUID() + "@example.com";
        String requestedPassword = UUID.randomUUID().toString();
        String requestedName = UUID.randomUUID().toString();
        Map<String, String> requestBody = Map.of(
                "name", requestedName,
                "email", requestedEmail,
                "password", requestedPassword
        );

         try {
             Response response = apiRequest()
                     .contentType("application/json")
                     .body(requestBody)
                     .when()
                     .post("/api/auth/register");
             accessToken = response.jsonPath().getString("accessToken");
             response.then()
                     .statusCode(200)
                     .body("success", is(true))
                     .body("accessToken", not(emptyOrNullString()))
                     .body("user.email", equalTo(requestedEmail))
                     .body("user.name", equalTo(requestedName));
         } finally {
             if (accessToken != null) {
                 deleteUser(accessToken);
             }
         }
    }

    @Test
    @DisplayName("Повторная регистрация с существующим email возвращает 403")
    void shouldReturn403WhenUserExists() {
        String accessToken = null;
        String requestedEmail = "qa-" + UUID.randomUUID() + "@example.com";
        String requestedPassword = UUID.randomUUID().toString();
        String requestedName = UUID.randomUUID().toString();
        Map<String, String> requestBody = Map.of(
                "name", requestedName,
                "email", requestedEmail,
                "password", requestedPassword
        );
        try {
            Response response = apiRequest()
                    .contentType("application/json")
                    .body(requestBody)
                    .when()
                    .post("/api/auth/register");
            accessToken = response.jsonPath().getString("accessToken");
            response.then()
                    .statusCode(200)
                    .body("success", is(true))
                    .body("accessToken", not(emptyOrNullString()));
            //Основная проверка
            Response repeatResponse = apiRequest()
                    .contentType("application/json")
                    .body(requestBody)
                    .when()
                    .post("/api/auth/register");
            repeatResponse.then()
                    .statusCode(403)
                    .body("success", is(false))
                    .body("message", equalTo("User already exists"));
        } finally {
            if (accessToken != null) {
                deleteUser(accessToken);
            }
        }
    }
    @ParameterizedTest
    @ValueSource (strings = {"name", "password", "email"})
    @DisplayName("Регистрация без обязательного поля возвращает 403")
    void shouldRejectRegistrationWithoutRequiredField(String missingField){
        String accessToken = null;
        String requestedEmail = "qa-" + UUID.randomUUID() + "@example.com";
        String requestedPassword = UUID.randomUUID().toString();
        String requestedName = UUID.randomUUID().toString();
        Map<String, String> requestBody = new HashMap<>(Map.of(
                "name", requestedName,
                "email", requestedEmail,
                "password", requestedPassword
        ));
        try {
            requestBody.remove(missingField);
            Response response = apiRequest()
                    .contentType("application/json")
                    .body(requestBody)
                    .when()
                    .post("/api/auth/register");
            accessToken = response.jsonPath().getString("accessToken");
            response.then()
                    .statusCode(403)
                    .body("success", is(false))
                    .body("message", equalTo("Email, password and name are required fields"));
        } finally {
            if (accessToken != null) {
                deleteUser(accessToken);
            }
        }
    }

    @ParameterizedTest
    @ValueSource (strings = {"name", "password", "email"})
    @DisplayName("Регистрация c пустым обязательным полем возвращает 403")
    void shouldRejectRegistrationEmptyRequiredField(String emptyField){
        String accessToken = null;
        String requestedEmail = "qa-" + UUID.randomUUID() + "@example.com";
        String requestedPassword = UUID.randomUUID().toString();
        String requestedName = UUID.randomUUID().toString();
        Map<String, String> requestBody = new HashMap<>(Map.of(
                "name", requestedName,
                "email", requestedEmail,
                "password", requestedPassword
        ));
        try {
            requestBody.replace(emptyField, "");
            Response response = apiRequest()
                    .contentType("application/json")
                    .body(requestBody)
                    .when()
                    .post("/api/auth/register");

            accessToken = response.jsonPath().getString("accessToken");
            response.then()
                    .statusCode(403)
                    .body("success", is(false))
                    .body("message", equalTo("Email, password and name are required fields"));
        } finally {
            if(accessToken != null) {
                deleteUser(accessToken);
            }
        }
    }
}
