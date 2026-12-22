package tests.web.pages;

import com.codeborne.selenide.SelenideElement;

import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.$;

public class MainPage {

    private final SelenideElement loginButton = $(byText("Войти в аккаунт"));
    private final SelenideElement placeAnOrderButton = $(byText("Оформить заказ"));

    public LoginPage goToLogin() {
        loginButton.click();
        return new LoginPage();
    }

    public void shouldBeOpenedHomePage() {
        placeAnOrderButton.shouldBe(visible);
    }
}
