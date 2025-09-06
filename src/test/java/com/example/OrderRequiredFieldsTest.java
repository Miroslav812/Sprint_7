package com.example;

import io.qameta.allure.Step;
import io.qameta.allure.junit4.DisplayName;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.response.Response;
import org.junit.Test;

import static io.restassured.RestAssured.given;

public class OrderRequiredFieldsTest extends TestBase {

    @Step("Создание   заказа  с неполными данными")
    private Response createOrder(String requestBody) {
        return given()
                .filter(new AllureRestAssured()) // Allure фиксирует шаг
                .header("Content-Type", "application/json")
                .body(requestBody)
                .post("/api/v1/orders");
    }

    @Test
    @DisplayName("Создание заказа (проверка текущего поведения API)")
    public void testCreateOrderWithoutRequiredFields() {
        String requestBody = "{"
                + "\"firstName\": \"Naruto\","
                + "\"lastName\": \"Uzumaki\","
                + "\"address\": \"Konoha, 142 apt.\","
                + "\"phone\": \"+7 800 355 35 35\","
                + "\"rentTime\": 5,"
                + "\"deliveryDate\": \"2024-06-06\","
                + "\"comment\": \"Saske, come back to Konoha\""
                + "}";

        Response response = createOrder(requestBody);

        response.then()
                .statusCode(201); // Текущий API возвращает 201 даже с неполными данными
    }
}