package tests.base;

import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

import java.util.Map;
import java.util.UUID;

import static org.hamcrest.Matchers.*;

public class AuthenticatedApiTest extends BaseApiTest{

    private String accessToken;

    protected String accessToken() {
        return accessToken;
    }

    @BeforeEach
    protected void createNewAccount() {
        String requestedEmail = "qa-" + UUID.randomUUID() + "@example.com";
        String requestedPassword = UUID.randomUUID().toString();
        String requestedName = UUID.randomUUID().toString();
        Map<String, String> newAccount = Map.of(
                "name", requestedName,
                "email", requestedEmail,
                "password", requestedPassword
        );
        Response response = apiRequest()
                .contentType("application/json")
                .body(newAccount)
                .when()
                .post("/api/auth/register");
        accessToken = response.jsonPath().getString("accessToken");
        response.then()
                .statusCode(200)
                .body("success", is(true))
                .body("accessToken", not(emptyOrNullString()));
    }

    @AfterEach
    protected void deleteAccount() {
        if(accessToken != null) {
            apiRequest().header("Authorization", accessToken)
                    .when()
                    .delete("/api/auth/user")
                    .then()
                    .statusCode(202);
        }
    }
}
