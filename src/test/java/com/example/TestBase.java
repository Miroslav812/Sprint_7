package com.example;

import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import org.junit.Before;
import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import org.slf4j.LoggerFactory;

public class TestBase {
    protected static final String BASE_URI = "https://qa-scooter.praktikum-services.ru";

    static {
        //      Отключаем логирование AllureLifecycle, чтобы не было ошибок в логах
        Logger allureLogger = (Logger) LoggerFactory.getLogger("io.qameta.allure.AllureLifecycle");
        allureLogger.setLevel(Level.OFF);
    }

    @Before
    public void setup() {
        RestAssured.baseURI = BASE_URI;
        RestAssured.config = RestAssuredConfig.config()
                .sslConfig(SSLConfig.sslConfig().relaxedHTTPSValidation());

        // Фильтр Allure для конкретного теста
        RestAssured.filters(new AllureRestAssured());
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }
}