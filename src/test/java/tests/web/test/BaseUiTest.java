package tests.web.test;

import com.codeborne.selenide.Configuration;
import io.qameta.allure.Allure;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

import static com.codeborne.selenide.Selenide.closeWebDriver;
import static com.codeborne.selenide.Selenide.open;

public class BaseUiTest {

    private static final String BASE_URI = "https://stellarburgers.education-services.ru";

    @BeforeEach
    void setUp() {
        Configuration.remote = System.getenv("BROWSER_REMOTE_URL");
        Configuration.browser = System.getenv().getOrDefault("UI_BROWSER", "chrome");
        Allure.parameter("browser", Configuration.browser);
        open(BASE_URI);
    }

    @AfterEach
    void closeBrowser() {
        closeWebDriver();
    }

}
