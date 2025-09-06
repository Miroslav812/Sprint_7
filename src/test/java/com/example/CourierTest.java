package com.example;

import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.qameta.allure.junit4.DisplayName;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Test;

import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class CourierTest extends TestBase {

    private int courierId;
    private String uniqueLogin;

    // Генерация уникального логина
    private String getUniqueLogin() {
        if (uniqueLogin == null) {
            uniqueLogin = "test_courier_" + UUID.randomUUID().toString().substring(0, 8);
        }
        return uniqueLogin;
    }

    // Вспомогательный метод с Allure фильтром
    private Response request(String method, String endpoint, String body) {
        return given()
                .filter(new AllureRestAssured()) // теперь фильтр внутри теста
                .header("Content-Type", "application/json")
                .body(body)
                .request(method, endpoint);
    }

    @Step("Удаление   курьера  с id={courierId}")
    private void deleteCourier(int courierId) {
        request("DELETE", "/api/v1/courier/" + courierId, "")
                .then()
                .statusCode(anyOf(is(200), is(404)));
    }

    @After
    public void tearDown() {
        if (courierId != 0) {
            deleteCourier(courierId);
        }
    }

    @Test
    @DisplayName("Успешное создание курьера")
    @Description("Проверяем, что новый курьер создаётся при корректных данных")
    public void testCreateCourierSuccess() {
        String login = getUniqueLogin();
        String body = String.format("{\"login\": \"%s\", \"password\": \"password123\", \"firstName\": \"Ivan\"}", login);

        request("POST", "/api/v1/courier", body)
                .then()
                .statusCode(201)
                .body("ok", equalTo(true));

        Response loginResponse = request("POST", "/api/v1/courier/login",
                String.format("{\"login\": \"%s\", \"password\": \"password123\"}", login));

        courierId = loginResponse.jsonPath().getInt("id");
    }

    @Test
    @DisplayName("Создание двух одинаковых курьеров")
    @Description("Проверяем, что нельзя создать второго курьера с тем же логином")
    public void testCreateDuplicateCourier() {
        String login = getUniqueLogin();
        String body = String.format("{\"login\": \"%s\", \"password\": \"password123\", \"firstName\": \"Ivan\"}", login);

        // Первый курьер
        request("POST", "/api/v1/courier", body);

        // Второй курьер с тем же логином
        request("POST", "/api/v1/courier", body)
                .then()
                .statusCode(409)
                .body("message", equalTo("Этот логин уже используется. Попробуйте другой."));

        Response loginResponse = request("POST", "/api/v1/courier/login",
                String.format("{\"login\": \"%s\", \"password\": \"password123\"}", login));

        courierId = loginResponse.jsonPath().getInt("id");
    }

    @Test
    @DisplayName("Создание курьера без логина")
    public void testCreateCourierWithoutLogin() {
        String body = "{\"password\": \"password123\", \"firstName\": \"Ivan\"}";

        request("POST", "/api/v1/courier", body)
                .then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }

    @Test
    @DisplayName("Создание курьера без пароля")
    public void testCreateCourierWithoutPassword() {
        String body = String.format("{\"login\": \"%s\", \"firstName\": \"Ivan\"}", getUniqueLogin());

        request("POST", "/api/v1/courier", body)
                .then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }

    @Test
    @DisplayName("Успешная авторизация курьера")
    public void testLoginCourierSuccess() {
        String login = getUniqueLogin();
        String body = String.format("{\"login\": \"%s\", \"password\": \"password123\", \"firstName\": \"Ivan\"}", login);

        request("POST", "/api/v1/courier", body);

        Response response = request("POST", "/api/v1/courier/login",
                String.format("{\"login\": \"%s\", \"password\": \"password123\"}", login));

        response.then()
                .statusCode(200)
                .body("id", notNullValue());

        courierId = response.jsonPath().getInt("id");
    }

    @Test
    @DisplayName("Авторизация без логина")
    public void testLoginCourierWithoutLogin() {
        String body = "{\"password\": \"password123\"}";

        request("POST", "/api/v1/courier/login", body)
                .then()
                .statusCode(400)
                .body("message", equalTo("Недостаточно данных для входа"));
    }

    @Test
    @DisplayName("Авторизация с неверными данными")
    public void testLoginCourierWithInvalidCredentials() {
        String body = "{\"login\": \"nonexistent\", \"password\": \"wrong\"}";

        request("POST", "/api/v1/courier/login", body)
                .then()
                .statusCode(404)
                .body("message", equalTo("Учетная запись не найдена"));
    }

    @Test
    @DisplayName("Авторизация под несуществующим пользователем")
    public void testLoginNonExistentCourier() {
        String body = "{\"login\": \"nonexistent_user\", \"password\": \"password123\"}";

        request("POST", "/api/v1/courier/login", body)
                .then()
                .statusCode(404)
                .body("message", equalTo("Учетная запись не найдена"));
    }
}