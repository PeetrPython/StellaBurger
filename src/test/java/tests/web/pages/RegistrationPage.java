package tests.web.pages;

import com.codeborne.selenide.SelenideElement;

import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$x;

public class RegistrationPage {


    private final SelenideElement labelPage = $(byText("Регистрация"));
    private final SelenideElement nameInput = $x("//label[normalize-space(.)='Имя']/following-sibling::*[1][self::input]");
    private final SelenideElement emailInput = $x("//label[normalize-space(.)='Email']/following-sibling::*[1][self::input]");
    private final SelenideElement passwordInput = $("input[name='Пароль']");
    private final SelenideElement registerButton = $(byText("Зарегистрироваться"));

    public void shouldBeOpened() {
        labelPage.shouldBe(visible);
    }

    public void setNameInput(String name) {
        nameInput.setValue(name);
    }

    public void setEmailInput(String email) {
        emailInput.setValue(email);
    }

    public void setPasswordInput(String password) {
        passwordInput.setValue(password);
    }

    public LoginPage submitRegistration() {
        registerButton.click();
        return new LoginPage();
    }
}
