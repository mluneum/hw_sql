package ru.netology.sql.test;

import org.junit.jupiter.api.*;
import ru.netology.sql.data.DataHelper;
import ru.netology.sql.data.SQLHelper;
import ru.netology.sql.pages.LoginPage;

import static com.codeborne.selenide.Selenide.open;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static ru.netology.sql.data.SQLHelper.cleanAuthCodes;
import static ru.netology.sql.data.SQLHelper.cleanDatabase;

public class BankTest {

    LoginPage loginPage;
    DataHelper.AuthInfo authInfo = DataHelper.getAuthInfoWithTestData();

    @AfterAll
    static void tearDownAll() {
        cleanDatabase();
    }

    @AfterEach
    void tearDown() {
        cleanAuthCodes();
    }

    @BeforeEach
    void setup() {
        loginPage = open("http://localhost:9999", LoginPage.class);
    }

    @Test
    @DisplayName("Should allow successful dashboard access using valid login and password")
    void shouldSuccessfulLogin() {
        var verificationPage = loginPage.validLogin(authInfo);
        var verificationCode = SQLHelper.getVerificationCode();
        verificationPage.validVerify(verificationCode.getCode());
    }

    @Test
    @DisplayName("Should get error notification if user is not exist in base")
    void shouldGetErrorNotificationIfLoginWithRandomUserWithoutAddingToBase() {
        var authInfo = DataHelper.generateRandomUser();
        loginPage.login(authInfo);
        loginPage.verifyErrorNotification("Ошибка! \nНеверно указан логин или пароль");
    }

    @Test
    @DisplayName("Should block user after three attempts with invalid password")
    void shouldBlockUserAfterThreeInputInvalidPassword() {
        var user = DataHelper.getAuthInfoWithTestData();

        var invalidPassword = DataHelper.getRandomPassword();
        loginPage.login(new DataHelper.AuthInfo(user.getLogin(), invalidPassword));
        loginPage.verifyErrorNotification("Ошибка! \nНеверно указан логин или пароль");

        open("http://localhost:9999/");
        invalidPassword = DataHelper.getRandomPassword();
        loginPage.login(new DataHelper.AuthInfo(user.getLogin(), invalidPassword));
        loginPage.verifyErrorNotification("Ошибка! \nНеверно указан логин или пароль");

        open("http://localhost:9999/");
        invalidPassword = DataHelper.getRandomPassword();
        loginPage.login(new DataHelper.AuthInfo(user.getLogin(), invalidPassword));
        loginPage.verifyErrorNotification("Ошибка! \nНеверно указан логин или пароль");

        String expected = "blocked";
        String actual = SQLHelper.getUserStatus(user.getLogin());
        assertEquals(expected, actual);

        open("http://localhost:9999/");
        loginPage.login(user);
        loginPage.verifyErrorNotification("Пользователь заблокирован");
    }
}

