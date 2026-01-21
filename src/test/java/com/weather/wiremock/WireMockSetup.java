package com.weather.wiremock;

import com.github.tomakehurst.wiremock.WireMockServer;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import org.junit.jupiter.api.*;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;

public class WireMockSetup {
    protected static WireMockServer wireMockServer;
    protected static Properties properties;
    protected static String wiremockHost;
    protected static int wiremockPort;

    @BeforeAll
    public static void startServer() throws IOException {
        properties = new Properties();
        InputStream inputStream = WireMockSetup.class.getClassLoader()
                .getResourceAsStream("config.properties");
        if (inputStream == null) {
            throw new IOException("Файл не найден!");
        }
        properties.load(inputStream);

        wiremockHost = properties.getProperty("wiremock.host", "localhost");
        wiremockPort = Integer.parseInt(properties.getProperty("wiremock.port", "8080"));

        String resourcesPath = new File("src/test/resources").getAbsolutePath();

        wireMockServer = new WireMockServer(
                options()
                        .port(wiremockPort)
                        .usingFilesUnderDirectory(resourcesPath)
        );
        wireMockServer.start();

        RestAssured.baseURI = "http://" + wiremockHost;
        RestAssured.port = wiremockPort;
        RestAssured.filters(new AllureRestAssured());
    }

    @AfterAll
    public static void stopServer() {
        if (wireMockServer != null) {
            wireMockServer.stop();
        }
    }
}
