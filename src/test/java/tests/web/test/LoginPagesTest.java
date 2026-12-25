package tests.web.test;

import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tests.support.TestAccountClient;
import tests.web.pages.LoginPage;
import tests.web.pages.MainPage;

import java.util.Map;

public class LoginPagesTest extends BaseUiTest {

    private final TestAccountClient accounts = new TestAccountClient();
    private String accessToken;

    @AfterEach
    void deleteTestAccount() {
        if (accessToken != null) {
            accounts.deleteUser(accessToken);
        }
    }

    @Test
    @DisplayName("Переход на страницу авторизации с главной страницы")
    void goToLoginPage() {
        MainPage mainPage = new MainPage();
        LoginPage loginPage = mainPage.goToLogin();
        loginPage.shouldBeOpened();
    }

    @Test
    @DisplayName("Переход на главную страницу после успешной авторизации")
    void redirectHomePageAfterSuccessfulAuthorization() {
        Map<String, String> accountData = accounts.createAccountData();
        Response registration = accounts.registerUser(accountData);

        accessToken = registration.jsonPath().getString("accessToken");
        registration.then().statusCode(200);

        MainPage mainPage = new MainPage();
        LoginPage loginPage = mainPage.goToLogin();
        loginPage.shouldBeOpened();
        loginPage.setLogin(accountData.get("email"), accountData.get("password"));
        loginPage.clickSubmitButtonLogin();
        mainPage.shouldBeOpenedHomePage();
    }

    @Test
    @DisplayName("Появление ошибки при вводе короткого пароля")
    void showErrorForShortPassword() {
        Map<String, String> accountData = accounts.createAccountData();

        MainPage mainPage = new MainPage();
        LoginPage loginPage = mainPage.goToLogin();
        loginPage.shouldBeOpened();
        loginPage.setLogin(accountData.get("email"), "test");
        loginPage.clickSubmitButtonLogin();
        loginPage.showErrorPassword();
    }


}
