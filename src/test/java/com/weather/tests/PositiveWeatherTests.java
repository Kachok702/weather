package com.weather.tests;



import com.weather.wiremock.WireMockSetup;
import io.qameta.allure.*;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import org.junit.jupiter.api.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.Objects;

import static io.restassured.RestAssured.given;


@Epic("Тестирование Weather API")
@Feature("Позитивные сценарии")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class PositiveWeatherTests extends WireMockSetup {

    private static final Logger logger = LoggerFactory.getLogger(PositiveWeatherTests.class);


    @Test
    @DisplayName("Тест погоды для Лондона")
    @Description("Проверка корректного ответа API для города Лондон")
    @Severity(SeverityLevel.CRITICAL)
    @Tag("smoke")
    @Tag("positive")
    @Step("Отправка запроса для города Лондон")
    public void testLondonWeather() {
        testSingleCity("London", "United Kingdom", 8);
    }

    @Test
    @DisplayName("Тест погоды для Парижа")
    @Description("Проверка корректного ответа API для города Париж")
    @Severity(SeverityLevel.CRITICAL)
    @Tag("smoke")
    @Tag("positive")
    @Step("Отправка запроса для города Париж")
    public void testParisWeather() {
        testSingleCity("Paris", "France", 7.3);
    }

    @Test
    @DisplayName("Тест погоды для Москвы")
    @Description("Проверка корректного ответа API для города Москва")
    @Severity(SeverityLevel.CRITICAL)
    @Tag("smoke")
    @Tag("positive")
    @Step("Отправка запроса для города Москва")
    public void testMoscowWeather() {
        testSingleCity("Moscow", "Russia", -10.0);
    }

    @Test
    @DisplayName("Тест погоды для Токио")
    @Description("Проверка корректного ответа API для города Токио")
    @Severity(SeverityLevel.CRITICAL)
    @Tag("smoke")
    @Tag("positive")
    @Step("Отправка запроса для города Токио")
    public void testTokyoWeather() {
        testSingleCity("Tokyo", "Japan", 31.2);
    }


    @Step("Тестирование погоды для города {city}")
    private void testSingleCity(String city, String location, double currentTemp) {
        Response response = given()
                .queryParam("key", "valid_key")
                .queryParam("q", city)
                .queryParam("lang", "ru")
                .log().uri()
                .when()
                .get("/v1/current.json");

        response.then().statusCode(200);

        JsonPath jsonPath = response.jsonPath();

        Map<String, Object> expectedValues = Map.of(
                "location.name", city,
                "location.country", location,
                "current.temp_c", currentTemp
        );

        compareAndLogDifferences(jsonPath, expectedValues);

        Allure.addAttachment("Response body for " + city,
                "application/json",
                response.getBody().asString());
    }


    @Step("Сравнение ожидаемых и фактических значений")
    private void compareAndLogDifferences(JsonPath actualJson, Map<String, Object> expectedValues) {
        StringBuilder comparisonLog = new StringBuilder("Сравнение значений:\n");

        expectedValues.forEach((path, expected) -> {
            Object actual = actualJson.get(path);
            String message;

            if (expected instanceof Number && actual instanceof Number) {
                double expectedNum = ((Number) expected).doubleValue();
                double actualNum = ((Number) actual).doubleValue();
                boolean matches = Math.abs(expectedNum - actualNum) <= 0.01;
                message = String.format("Поле '%s': %s (ожидалось: %s) - %s",
                        path, actual, expected, matches ? "СОВПАДАЕТ" : "РАСХОЖДЕНИЕ");
                logger.info(matches ? message : "ВНИМАНИЕ: " + message);
            } else if (!Objects.equals(expected, actual)) {
                message = String.format("Поле '%s': получено '%s', ожидалось '%s' - РАСХОЖДЕНИЕ",
                        path, actual, expected);
                logger.warn(message);
            } else {
                message = String.format("Поле '%s': %s - СОВПАДАЕТ", path, expected);
                logger.info(message);
            }

            comparisonLog.append(message).append("\n");
        });

        Allure.addAttachment("Сравнение значений", "text/plain", comparisonLog.toString());
    }
}
