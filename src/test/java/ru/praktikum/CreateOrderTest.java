package ru.praktikum;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.*;
import ru.praktikum.api.OrderApi;
import ru.praktikum.api.UserApi;
import ru.praktikum.models.Order;
import ru.praktikum.models.User;
import io.qameta.allure.Step;

import java.util.Arrays;
import java.util.List;
import java.util.ArrayList;

import static org.hamcrest.Matchers.*;

public class CreateOrderTest {

    private static OrderApi orderApi;
    private static UserApi userApi;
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
        User user = new User("Texxunique_email@mail.ru", "password123", "John Doe");
        Response response = userApi.createUser(user);
        userId = response.jsonPath().getString("user.id");

        User loginUser = new User("Texxunique_email@mail.ru", "password123", "John Doe");
        Response loginResponse = userApi.loginUser(loginUser);
        accessToken = userApi.extractAndFormatToken(loginResponse);
    }

    @AfterEach
    public void cleanUp() {
        if (userId != null && !userId.isEmpty()) {
            userApi.deleteUser(userId);
        }
    }

    /**
     * Тестирует создание заказа без авторизации.
     * Ожидаемый результат: ошибка авторизации (код 401).
     * НО ПРИ ТЕСТИРОВАНИИ ЧЕРЕЗ Postman ТАК ЖЕ 200, ПЕРЕДАЕТСЯ БЕЗ ЗАГОЛОВКА И БЕЗ ТОКЕНА
     * ДЕФЕКТ!!!
     */
    @Step("Создание заказа без авторизации")
    @Test
    public void testCreateOrderWithoutAuthorization() {
        List<String> ingredients = Arrays.asList("61c0c5a71d1f82001bdaaa6d", "61c0c5a71d1f82001bdaaa6f");
        Order order = new Order(ingredients);
        Response response = orderApi.createOrder(order, "");
        response.then()
                .statusCode(401)
                .body("message", equalTo("You should be authorised"));
    }

    @Step("Создание заказа с ингредиентами")
    @Test
    public void testCreateOrderWithIngredients() {
        List<String> ingredients = Arrays.asList("61c0c5a71d1f82001bdaaa6d", "61c0c5a71d1f82001bdaaa6f");
        Order order = new Order(ingredients);
        Response response = orderApi.createOrder(order, accessToken);
        response.then()
                .statusCode(200)
                .body("success", equalTo(true));
    }

    @Step("Создание заказа без ингредиентов")
    @Test
    public void testCreateOrderWithoutIngredients() {
        Order order = new Order(new ArrayList<>());
        Response response = orderApi.createOrder(order, accessToken);
        response.then()
                .statusCode(400)
                .body("message", equalTo("Ingredient ids must be provided"));
    }

    @Step("Создание заказа с неверным хешем ингредиентов")
    @Test
    public void testCreateOrderWithInvalidIngredientsHash() {
        List<String> ingredients = Arrays.asList("invalid_hash");
        Order order = new Order(ingredients);
        Response response = orderApi.createOrder(order, accessToken);
        response.then()
                .statusCode(500);
    }
}