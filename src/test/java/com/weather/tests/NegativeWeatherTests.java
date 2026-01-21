package com.weather.tests;

import com.weather.wiremock.WireMockSetup;
import io.qameta.allure.*;
import io.restassured.response.Response;
import org.junit.jupiter.api.*;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@Epic("Тестирование Weather API")
@Feature("Негативные сценарии")
public class NegativeWeatherTests extends WireMockSetup {

    @Test
    @DisplayName("Тест ошибки при неверном URL API")
    @Description("Проверка, что при неверном URL API возвращается ошибка 1005")
    @Severity(SeverityLevel.NORMAL)
    @Tag("negative")
    @Tag("errors")
    @Step("Отправка запроса с неверным URL")
    public void testInvalidApiUrl() {
        Response response = given()
                .when()
                .get("/v1/current_invalid.json")
                .then()
                .statusCode(404)
                .body("error.code", equalTo(1005))
                .body("error.message", equalTo("API URL is invalid."))
                .extract()
                .response();

        Allure.addAttachment("Error response",
                "application/json",
                response.getBody().asString());
    }

    @Test
    @DisplayName("Тест ошибки при отсутствии API ключа")
    @Description("Проверка, что при отсутствии API ключа возвращается ошибка 1002")
    @Severity(SeverityLevel.NORMAL)
    @Tag("negative")
    @Tag("errors")
    @Step("Отправка запроса без API ключа")
    public void testNoApiKey() {
        Response response = given()
                .queryParam("q", "Moscow")
                .queryParam("lang", "ru")
                .when()
                .get("/v1/current.json")
                .then()
                .statusCode(401)
                .body("error.code", equalTo(1002))
                .body("error.message", equalTo("API key is invalid or not provided."))
                .extract()
                .response();

        Allure.addAttachment("Error response",
                "application/json",
                response.getBody().asString());
    }

    @Test
    @DisplayName("Тест ошибки при отсутствии параметра q")
    @Description("Проверка, что при отсутствии параметра q возвращается ошибка 1003")
    @Severity(SeverityLevel.NORMAL)
    @Tag("negative")
    @Tag("errors")
    @Step("Отправка запроса без параметра города")
    public void testNoQueryParameter() {
        Response response = given()
                .queryParam("key", "valid_key")
                .queryParam("lang", "ru")
                .when()
                .get("/v1/current.json")
                .then()
                .statusCode(400)
                .body("error.code", equalTo(1003))
                .body("error.message", equalTo("Parameter q is missing."))
                .extract()
                .response();

        Allure.addAttachment("Error response",
                "application/json",
                response.getBody().asString());
    }

    @Test
    @DisplayName("Тест ошибки при неверном параметре q (город не найден)")
    @Description("Проверка, что при неверном городе возвращается ошибка 1006")
    @Severity(SeverityLevel.NORMAL)
    @Tag("negative")
    @Tag("errors")
    @Step("Отправка запроса с несуществующим городом")
    public void testInvalidCity() {
        Response response = given()
                .queryParam("key", "valid_key")
                .queryParam("q", "Qwerty")
                .queryParam("lang", "ru")
                .when()
                .get("/v1/current.json")
                .then()
                .statusCode(400)
                .body("error.code", equalTo(1006))
                .body("error.message", equalTo("No matching location found."))
                .extract()
                .response();

        Allure.addAttachment("Error response",
                "application/json",
                response.getBody().asString());
    }
}
