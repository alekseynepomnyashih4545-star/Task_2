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

    @BeforeAll
    public static void setup() {
        RestAssured.baseURI = "https://stellarburgers.education-services.ru";
        userApi = new UserApi();
    }

    @BeforeEach
    public void prepareTestData() {
        User user = new User("TWUPZxunique_email@mail.ru", "password123", "John Doe");
        Response response = userApi.createUser(user);
        userId = response.jsonPath().getString("user.id");

        User loginUser = new User("TWUPZxunique_email@mail.ru", "password123", "John Doe");
        Response loginResponse = userApi.loginUser(loginUser);
        accessToken = userApi.extractAndFormatToken(loginResponse);
    }

    @AfterEach
    public void cleanUp() {
        if (userId != null && !userId.isEmpty()) {
            userApi.deleteUser(userId);
        }
    }

    @Step("Изменение данных пользователя с авторизацией (имя)")
    @Test
    public void testUpdateUserNameWithAuthorization() {
        User updatedUser = new User(null, null, "John Updated");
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
        User updatedUser = new User(newEmail, null, null);
        Response response = userApi.updateUser(updatedUser, accessToken);
        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("user.email", equalTo(newEmail));
    }

    @Step("Изменение данных пользователя с авторизацией (пароль)")
    @Test
    public void testUpdateUserPasswordWithAuthorization() {
        User updatedUser = new User(null, "new_password123", null);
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