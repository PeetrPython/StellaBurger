package tests.web.test;

import io.qameta.allure.Allure;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tests.support.TestAccountClient;
import tests.web.pages.LoginPage;
import tests.web.pages.MainPage;

import java.util.Map;

import static com.codeborne.selenide.Selenide.closeWebDriver;
import static com.codeborne.selenide.Selenide.open;
import com.codeborne.selenide.Configuration;

public class LoginPagesTest {

    private static final String BASE_URI = "https://stellarburgers.education-services.ru";
    private final TestAccountClient accounts = new TestAccountClient();
    private String accessToken;

    @BeforeEach
    void openStellaBurger() {
        Configuration.remote = System.getenv("BROWSER_REMOTE_URL");
        Configuration.browser = System.getenv().getOrDefault("UI_BROWSER", "chrome");
        Allure.parameter("browser", Configuration.browser);
        open(BASE_URI);
    }

    @AfterEach
    void closeBrowser() {
        closeWebDriver();
    }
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


}
