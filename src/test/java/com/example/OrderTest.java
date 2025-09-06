package com.example;

import io.qameta.allure.Step;
import io.qameta.allure.junit4.DisplayName;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.response.Response;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import java.util.Arrays;
import java.util.Collection;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@RunWith(Parameterized.class)
public class OrderTest extends TestBase {
    private final String[] color;
    private final String description;

    public OrderTest(String[] color, String description) {
        this.color = color;
        this.description = description;
    }

    @Parameterized.Parameters(name = "Цвет самоката: {1}")
    public static Collection<Object[]> data() {
        return Arrays.asList(new Object[][]{
                {new String[]{"BLACK"}, "Черный"},
                {new String[]{"GREY"}, "Серый"},
                {new String[]{"BLACK", "GREY"}, "Оба цвета"},
                {new String[]{}, "Без цвета"}
        });
    }

    @Step("Создание  заказа  с цветом: {description}")
    private Response createOrder(String requestBody) {
        return given()
                .filter(new AllureRestAssured()) // Allure логирует запрос
                .header("Content-type", "application/json")
                .body(requestBody)
                .post("/api/v1/orders");
    }

    @Step("Отмена заказа с треком: {track}")
    private void cancelOrder(int track) {
        given()
                .filter(new AllureRestAssured())
                .header("Content-type", "application/json")
                .body(String.format("{\"track\": %d}", track))
                .put("/api/v1/orders/cancel");
    }

    @Test
    @DisplayName("Создание заказа с разными цветами")
    public void testCreateOrderWithDifferentColors() {
        String colorJson = color.length > 0
                ? String.format("\"color\": [\"%s\"]", String.join("\", \"", color))
                : "\"color\": []";

        String requestBody = "{" +
                "\"firstName\": \"Naruto\"," +
                "\"lastName\": \"Uzumaki\"," +
                "\"address\": \"Konoha, 142 apt.\"," +
                "\"metroStation\": 4," +
                "\"phone\": \"+7 800 355 35 35\"," +
                "\"rentTime\": 5," +
                "\"deliveryDate\": \"2024-06-06\"," +
                "\"comment\": \"Saske, come back to Konoha\"," +
                colorJson +
                "}";

        Response response = createOrder(requestBody);

        response.then()
                .statusCode(201)
                .body("track", notNullValue());

        // Отменяем заказ, чтобы не засорять базу
        int track = response.jsonPath().getInt("track");
        cancelOrder(track);
    }

    @Test
    @DisplayName("Получение списка заказов")
    public void testGetOrdersList() {
        Response response = given()
                .filter(new AllureRestAssured()) // Allure логирует запрос
                .get("/api/v1/orders");

        response.then()
                .statusCode(200)
                .body("orders", notNullValue())
                .body("orders.size()", greaterThanOrEqualTo(0));
    }
}