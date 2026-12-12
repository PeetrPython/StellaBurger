package tests.api;

import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import tests.base.BaseApiTest;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.hamcrest.Matchers.*;

public class LoginApiTest extends BaseApiTest {


    private void deleteUser(String accessToken) {
        apiRequest().header("Authorization", accessToken)
                .when()
                .delete("/api/auth/user")
                .then()
                .statusCode(202);
    }

    private Map<String, String> createAccountData() {
        String requestedEmail = "qa-" + UUID.randomUUID() + "@example.com";
        String requestedPassword = UUID.randomUUID().toString();
        String requestedName = UUID.randomUUID().toString();

        Map<String, String> newAccount = Map.of(
                "name", requestedName,
                "email", requestedEmail,
                "password", requestedPassword
        );
        return newAccount;
    }

    private Response registerUser(Map<String, String> accountData) {
        Response createAccount = apiRequest()
                .contentType("application/json")
                .body(accountData)
                .when()
                .post("/api/auth/register");
        return createAccount;
    }

    @Test
    @DisplayName("Вход с корректными email и паролем возвращает 200")
    void shouldLoginWithValidCredentials() {
        String token = null;
        Map<String, String> accountData = createAccountData();

        try {
            Response createAccount = registerUser(accountData);
            token = createAccount.jsonPath().getString("accessToken");
            createAccount.then()
                    .statusCode(200)
                    .body("success", is(true))
                    .body("accessToken", not(emptyOrNullString()));

            Map<String, String> loginRequestBody = Map.of("email", accountData.get("email"), "password", accountData.get("password"));

            Response loginResponse = apiRequest()
                    .contentType("application/json")
                    .body(loginRequestBody)
                    .when()
                    .post("/api/auth/login");
            loginResponse.then()
                    .statusCode(200)
                    .body("success", is(true))
                    .body("user.email", equalTo(loginRequestBody.get("email")))
                    .body("user.name", equalTo(accountData.get("name")))
                    .body("accessToken", not(emptyOrNullString()))
                    .body("refreshToken", not(emptyOrNullString()));
        } finally {
            if (token != null) {
                deleteUser(token);
            }
        }
    }

    @Test
    @DisplayName("Вход с неверным паролем возвращает 401")
    void shouldRejectLoginWithWrongPassword() {
        String token = null;
        Map<String, String> accountData = createAccountData();
        try {
            Response createAccount = registerUser(accountData);
            token = createAccount.jsonPath().getString("accessToken");
            createAccount.then()
                    .statusCode(200)
                    .body("success", is(true))
                    .body("accessToken", not(emptyOrNullString()));


            Map<String, String> loginRequestBody = Map.of("email", accountData.get("email"), "password", "test");

            Response loginResponse = apiRequest()
                    .contentType("application/json")
                    .body(loginRequestBody)
                    .when()
                    .post("/api/auth/login");
            loginResponse.then()
                    .statusCode(401)
                    .body("success", is(false))
                    .body("message", equalTo("email or password are incorrect"));
        } finally {
            if (token != null) {
                deleteUser(token);
            }
        }
    }

    @Test
    @DisplayName("Вход с email и паролем, равными null, возвращает 401")
    void shouldRejectWhenNullCredentials() {
        Map<String, String> loginRequestBody = new HashMap<>();
        loginRequestBody.put("email", null);
        loginRequestBody.put("password", null);

        Response loginResponse = apiRequest()
                .contentType("application/json")
                .body(loginRequestBody)
                .when()
                .post("/api/auth/login");
        loginResponse.then()
                .statusCode(401)
                .body("success", is(false))
                .body("message", equalTo("email or password are incorrect"));

    }

    @Test
    @DisplayName("Вход с пустыми email и паролем возвращает 401")
    void shouldRejectWhenEmptyCredentials() {
        Map<String, String> loginRequestBody = new HashMap<>();
        loginRequestBody.put("email", "");
        loginRequestBody.put("password", "");

        Response loginResponse = apiRequest()
                .contentType("application/json")
                .body(loginRequestBody)
                .when()
                .post("/api/auth/login");
        loginResponse.then()
                .statusCode(401)
                .body("success", is(false))
                .body("message", equalTo("email or password are incorrect"));

    }
    @Test
    @DisplayName("Вход с пустым email возвращает 401")
    void shouldRejectWhenEmptyEmail() {
        String token = null;
        Map<String, String> accountData = createAccountData();
        try {
            Response createAccount = registerUser(accountData);
            token = createAccount.jsonPath().getString("accessToken");
            createAccount.then()
                    .statusCode(200)
                    .body("success", is(true))
                    .body("accessToken", not(emptyOrNullString()));


            Map<String, String> loginRequestBody = Map.of("email", "", "password", accountData.get("password"));

            Response loginResponse = apiRequest()
                    .contentType("application/json")
                    .body(loginRequestBody)
                    .when()
                    .post("/api/auth/login");
            loginResponse.then()
                    .statusCode(401)
                    .body("success", is(false))
                    .body("message", equalTo("email or password are incorrect"));
        } finally {
            if (token != null) {
                deleteUser(token);
            }
        }
    }

    @Test
    @DisplayName("Вход с пустым паролем возвращает 401")
    void shouldRejectWhenEmptyPassword() {
        String token = null;
        Map<String, String> accountData = createAccountData();
        try {
            Response createAccount = registerUser(accountData);
            token = createAccount.jsonPath().getString("accessToken");
            createAccount.then()
                    .statusCode(200)
                    .body("success", is(true))
                    .body("accessToken", not(emptyOrNullString()));


            Map<String, String> loginRequestBody = Map.of("email", accountData.get("email"), "password", "");

            Response loginResponse = apiRequest()
                    .contentType("application/json")
                    .body(loginRequestBody)
                    .when()
                    .post("/api/auth/login");
            loginResponse.then()
                    .statusCode(401)
                    .body("success", is(false))
                    .body("message", equalTo("email or password are incorrect"));
        } finally {
            if (token != null) {
                deleteUser(token);
            }
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"email", "password"})
    @DisplayName("Вход с отсутствующим одним обязательным полем возвращает 401")
    void shouldRejectLoginWithoutRequiredField(String missingField) {
        String token = null;
        Map<String, String> accountData = createAccountData();
        try {
            Response createAccount = registerUser(accountData);
            token = createAccount.jsonPath().getString("accessToken");
            createAccount.then()
                    .statusCode(200)
                    .body("success", is(true))
                    .body("accessToken", not(emptyOrNullString()));


            Map<String, String> loginRequestBody = new HashMap<>(Map.of(
                    "email", accountData.get("email"),
                    "password", accountData.get("password")
            ));

            loginRequestBody.remove(missingField);

            Response loginResponse = apiRequest()
                    .contentType("application/json")
                    .body(loginRequestBody)
                    .when()
                    .post("/api/auth/login");
            loginResponse.then()
                    .statusCode(401)
                    .body("success", is(false))
                    .body("message", equalTo("email or password are incorrect"));
        } finally {
            if (token != null) {
                deleteUser(token);
            }
        }
    }
}
