package com.example.practiceapi;

import com.sun.net.httpserver.HttpServer;
import io.restassured.RestAssured;
import java.io.IOException;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;

class ProductApiTest {

    private static HttpServer api;

    @BeforeAll
    static void setUp() throws IOException {
        api = PracticeApi.start(0);
        RestAssured.port = api.getAddress().getPort();
    }

    @AfterAll
    static void tearDown() {
        api.stop(0);
    }
}
