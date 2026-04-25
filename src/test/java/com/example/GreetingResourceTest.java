package com.example;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;

@QuarkusTest
class GreetingResourceTest {
    @Test
    void testHelloEndpoint() {
        given()
          .header("X-Requested-With","JavaScript")
          .when().get("/hello")
          .then()
             .statusCode(499);
    }

}
