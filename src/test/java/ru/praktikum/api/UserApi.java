package ru.praktikum.api;

import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import ru.praktikum.models.User;


public class UserApi {
    @Step("Создание пользователя")
    public Response createUser(User user) {
        return RestAssured.given()
                .contentType("application/json")
                .body(user)
                .when()
                .post("/api/auth/register");
    }

    @Step("Авторизация пользователя")
    public Response loginUser(User user) {
        return RestAssured.given()
                .contentType("application/json")
                .body(user)
                .when()
                .post("/api/auth/login");
    }

    @Step("Изменение пользователя")
    public Response updateUser(User user, String accessToken) {
        return RestAssured.given()
                .contentType("application/json")
                .header("Authorization", accessToken)
                .body(user)
                .when()
                .patch("/api/auth/user");
    }

    @Step("Удаление пользователя")
    public Response deleteUser(String accessToken) {
        return RestAssured.given()
                .header("Authorization", accessToken)
                .when()
                .delete("/api/auth/user");
    }

    public String extractAndFormatToken(Response response) {
        String rawToken = response.jsonPath().getString("accessToken");
        return rawToken != null ? rawToken : "";
    }
}