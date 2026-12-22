package tests.web.pages;


import com.codeborne.selenide.SelenideElement;

import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.$;

public class LoginPage {

    private final SelenideElement emailInput = $("input[name='name']");
    private final SelenideElement passwordInput = $("input[name='Пароль']");
    private final SelenideElement submitButton = $(byText("Войти"));


    public void shouldBeOpened() {
        emailInput.shouldBe(visible);
    }

    public void setLogin(String email, String password) {
        emailInput.setValue(email);
        passwordInput.setValue(password);
    }

    public void clickSubmitButtonLogin() {
        submitButton.click();
    }
}
