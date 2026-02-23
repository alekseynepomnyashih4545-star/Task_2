package ru.praktikum;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.*;
import ru.praktikum.api.UserApi;
import ru.praktikum.models.User;
import io.qameta.allure.Step;

import static org.hamcrest.Matchers.*;

public class UpdateUserTest {

    private static UserApi userApi;
    private String userId;
    private String accessToken;
    private User originalUser;

    @BeforeAll
    public static void setup() {
        RestAssured.baseURI = "https://stellarburgers.education-services.ru";
        userApi = new UserApi();
    }

    @BeforeEach
    public void prepareTestData() {
        String email = "user_" + System.currentTimeMillis() + "@mail.ru";
        originalUser = new User(email, "password123", "John Doe");
        Response response = userApi.createUser(originalUser);
        userId = response.jsonPath().getString("user.id");

        Response loginResponse = userApi.loginUser(originalUser);
        accessToken = userApi.extractAndFormatToken(loginResponse);
    }

    @AfterEach
    public void cleanUp() {
        if (userId != null && !userId.isEmpty()) {
            userApi.deleteUser(accessToken);
        }
    }

    @Step("Изменение данных пользователя с авторизацией (имя)")
    @Test
    public void testUpdateUserNameWithAuthorization() {
        // Передаем все обязательные поля, меняя только имя
        User updatedUser = new User(originalUser.getEmail(), originalUser.getPassword(), "John Updated");
        Response response = userApi.updateUser(updatedUser, accessToken);
        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("user.name", equalTo("John Updated"));
    }

    @Step("Изменение данных пользователя с авторизацией (email)")
    @Test
    public void testUpdateUserEmailWithAuthorization() {
        String newEmail = "updated_" + System.currentTimeMillis() + "@mail.ru";
        // Передаем все обязательные поля, меняя только email
        User updatedUser = new User(newEmail, originalUser.getPassword(), originalUser.getName());
        Response response = userApi.updateUser(updatedUser, accessToken);
        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("user.email", equalTo(newEmail));
    }

    @Step("Изменение данных пользователя с авторизацией (пароль)")
    @Test
    public void testUpdateUserPasswordWithAuthorization() {
        // Передаем все обязательные поля, меняя только пароль
        User updatedUser = new User(originalUser.getEmail(), "new_password123", originalUser.getName());
        Response response = userApi.updateUser(updatedUser, accessToken);
        response.then()
                .statusCode(200)
                .body("success", equalTo(true));
    }

    @Step("Изменение данных пользователя без авторизации")
    @Test
    public void testUpdateUserWithoutAuthorization() {
        User updatedUser = new User("xunique_email@mail.ru", "password123", "John Doe");
        Response response = userApi.updateUser(updatedUser, "");
        response.then()
                .statusCode(401)
                .body("message", equalTo("You should be authorised"));
    }
}