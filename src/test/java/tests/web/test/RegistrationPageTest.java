package tests.web.test;

import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tests.support.TestAccountClient;
import tests.web.pages.LoginPage;
import tests.web.pages.MainPage;
import tests.web.pages.RegistrationPage;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;

public class RegistrationPageTest extends BaseUiTest {

    private final TestAccountClient accounts = new TestAccountClient();
    private Map<String, String> submittedAccount;

    @AfterEach
    void deleteTestAccount() {
        if (submittedAccount == null) {
            return;
        }

        // Входим через API с данными из формы, даже если проверка перехода упала.
        Response login = accounts.loginUser(submittedAccount);
        login.then().statusCode(200);
        String accessToken = login.jsonPath().getString("accessToken");
        assertFalse(accessToken == null || accessToken.isBlank(), "Для удаления аккаунта нужен токен");
        accounts.deleteUser(accessToken);
    }

    @Test
    @DisplayName("Переход на страницу регистрации")
    void goToRegistrationPage() {
        RegistrationPage registrationPage = new MainPage().goToLogin().goToRegistration();
        registrationPage.shouldBeOpened();
    }

    @Test
    @DisplayName("Переход на страницу входа после успешной регистрации")
    void redirectToLoginPageAfterSuccessfulRegistration() {
        RegistrationPage registrationPage = new MainPage().goToLogin().goToRegistration();
        registrationPage.shouldBeOpened();

        Map<String, String> accountData = accounts.createAccountData();
        registrationPage.setNameInput(accountData.get("name"));
        registrationPage.setEmailInput(accountData.get("email"));
        registrationPage.setPasswordInput(accountData.get("password"));

        // Сохраняем данные до отправки формы, чтобы @AfterEach мог удалить аккаунт.
        submittedAccount = accountData;
        LoginPage loginPage = registrationPage.submitRegistration();
        loginPage.shouldBeOpened();
    }
}
