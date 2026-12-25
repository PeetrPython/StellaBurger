package tests.support;

import io.restassured.response.Response;
import tests.base.BaseApiTest;

import java.util.Map;
import java.util.UUID;

public class TestAccountClient extends BaseApiTest {

    public Map<String, String> createAccountData() {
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

    public Response registerUser(Map<String, String> accountData) {
        return apiRequest()
                .contentType("application/json")
                .body(accountData)
                .when()
                .post("/api/auth/register");
    }

    public Response loginUser(Map<String, String> accountData) {
        Map<String, String> credentials = Map.of(
                "email", accountData.get("email"),
                "password", accountData.get("password")
        );
        return apiRequest()
                .contentType("application/json")
                .body(credentials)
                .when()
                .post("/api/auth/login");
    }

    public void deleteUser(String accessToken) {
        apiRequest().header("Authorization", accessToken)
                .when()
                .delete("/api/auth/user")
                .then()
                .statusCode(202);
    }
}
