package tests.web.pages;


import com.codeborne.selenide.SelenideElement;

import static com.codeborne.selenide.Condition.exactText;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.$;

public class LoginPage {

    private final SelenideElement emailInput = $("input[name='name']");
    private final SelenideElement passwordInput = $("input[name='Пароль']");
    private final SelenideElement submitButton = $(byText("Войти"));
    private final SelenideElement registerButton = $(byText("Зарегистрироваться"));
    private final SelenideElement errorPassword = $(byText("Некорректный пароль"));


    public void shouldBeOpened() {
        // Поле Email есть и на регистрации, поэтому проверяем заголовок формы.
        $("h2").shouldBe(visible).shouldHave(exactText("Вход"));
        emailInput.shouldBe(visible);
    }

    public void setLogin(String email, String password) {
        emailInput.setValue(email);
        passwordInput.setValue(password);
    }

    public void clickSubmitButtonLogin() {
        submitButton.click();
    }

    public RegistrationPage goToRegistration() {
        registerButton.click();
        return new RegistrationPage();
    }

    public void showErrorPassword() {
        errorPassword.shouldBe(visible);
    }
}
