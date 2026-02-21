package ru.praktikum;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.*;
import ru.praktikum.api.UserApi;
import ru.praktikum.models.User;
import io.qameta.allure.Step;

import static org.hamcrest.Matchers.*;

public class LoginUserTest {

    private static UserApi userApi;
    private static String userId;
    private static String testEmail = "Tunique_email@mail.ru";
    private static String testPassword = "password123";

    @BeforeAll
    public static void setup() {
        RestAssured.baseURI = "https://stellarburgers.education-services.ru";
        userApi = new UserApi();

        User user = new User(testEmail, testPassword, "John Doe");
        Response response = userApi.createUser(user);
        userId = response.jsonPath().getString("user.id");
    }

    @AfterAll
    public static void cleanUp() {
        if (userId != null && !userId.isEmpty()) {
            userApi.deleteUser(userId);
        }
    }

    @Step("Успешный логин существующего пользователя")
    @Test
    public void testSuccessfulLogin() {
        User validUser = new User(testEmail, testPassword, "John Doe");
        Response response = userApi.loginUser(validUser);
        response.then()
                .statusCode(200)
                .body("success", equalTo(true));
    }

    @Step("Логин с неверным email")
    @Test
    public void testFailedLoginWithInvalidEmail() {
        User invalidUser = new User("invalid_email@mail.ru", testPassword, "John Doe");
        Response response = userApi.loginUser(invalidUser);
        response.then()
                .statusCode(401)
                .body("message", equalTo("email or password are incorrect"));
    }

    @Step("Логин с неверным паролем")
    @Test
    public void testFailedLoginWithInvalidPassword() {
        User invalidUser = new User(testEmail, "wrong_password", "John Doe");
        Response response = userApi.loginUser(invalidUser);
        response.then()
                .statusCode(401)
                .body("message", equalTo("email or password are incorrect"));
    }
}