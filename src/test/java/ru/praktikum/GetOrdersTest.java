package ru.praktikum;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.*;
import ru.praktikum.api.OrderApi;
import ru.praktikum.api.UserApi;
import ru.praktikum.models.User;
import io.qameta.allure.Step;

import static org.hamcrest.Matchers.*;

public class GetOrdersTest {

    private static UserApi userApi;
    private static OrderApi orderApi;
    private String accessToken;
    private String userId;

    @BeforeAll
    public static void setup() {
        RestAssured.baseURI = "https://stellarburgers.education-services.ru";
        orderApi = new OrderApi();
        userApi = new UserApi();
    }

    @BeforeEach
    public void prepareTestData() {
        User user = new User("Trexxunique_email@mail.ru", "password123", "John Doe");
        Response response = userApi.createUser(user);
        userId = response.jsonPath().getString("user.id");

        User loginUser = new User("Trexxunique_email@mail.ru", "password123", "John Doe");
        Response loginResponse = userApi.loginUser(loginUser);
        accessToken = userApi.extractAndFormatToken(loginResponse);
    }

    @AfterEach
    public void cleanUp() {
        if (userId != null && !userId.isEmpty()) {
            userApi.deleteUser(userId);
        }
    }

    @Step("Получение заказов авторизованным пользователем")
    @Test
    public void testGetOrdersWithAuthorization() {
        Response response = orderApi.getOrders(accessToken);
        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("orders", notNullValue());
    }

    @Step("Получение заказов без авторизации")
    @Test
    public void testGetOrdersWithoutAuthorization() {
        Response response = orderApi.getOrders("");
        response.then()
                .statusCode(401)
                .body("message", equalTo("You should be authorised"));
    }
}