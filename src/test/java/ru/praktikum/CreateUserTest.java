package ru.praktikum;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.*;
import ru.praktikum.api.UserApi;
import ru.praktikum.models.User;
import io.qameta.allure.Step;

import java.util.UUID;

import static org.hamcrest.Matchers.equalTo;

public class CreateUserTest {

    private static UserApi userApi;
    private String userId;

    @BeforeAll
    public static void setup() {
        RestAssured.baseURI = "https://stellarburgers.education-services.ru";
        userApi = new UserApi();
    }

    @BeforeEach
    public void prepareTestData() {
    }

    @AfterEach
    public void cleanUp() {
        if (userId != null && !userId.isEmpty()) {
            userApi.deleteUser(userId);
        }
    }

    @Step("Создание уникального пользователя")
    @Test
    public void testCreateUniqueUser() {
        String uniqueEmail = "user_" + System.currentTimeMillis() + "@mail.ru";
        User uniqueUser = new User(uniqueEmail, "password123", "John Doe");
        Response response = userApi.createUser(uniqueUser);
        response.then()
                .statusCode(200)
                .body("success", equalTo(true));
        userId = response.jsonPath().getString("user.id");
    }

    @Step("Создание существующего пользователя")
    @Test
    public void testCreateExistingUser() {
        String email = "user_" + System.currentTimeMillis() + "@mail.ru";
        User existingUser = new User(email, "password123", "John Doe");

        // Создаем пользователя первый раз
        Response firstResponse = userApi.createUser(existingUser);
        firstResponse.then()
                .statusCode(200);

        String firstUserId = firstResponse.jsonPath().getString("user.id");

        // Повторяем попытку создать существующего пользователя
        Response secondResponse = userApi.createUser(existingUser);
        secondResponse.then()
                .statusCode(403)
                .body("message", equalTo("User already exists"));

        // Удаляем созданного пользователя
        if (firstUserId != null) {
            userApi.deleteUser(firstUserId);
        }
    }

    @Step("Создание пользователя с отсутствующим обязательным полем")
    @Test
    public void testCreateUserWithMissingField() {
        String email = "user_" + System.currentTimeMillis() + "@mail.ru";
        User incompleteUser = new User(email, "", "John Doe");
        Response response = userApi.createUser(incompleteUser);
        response.then()
                .statusCode(403)
                .body("message", equalTo("Email, password and name are required fields"));
    }
}