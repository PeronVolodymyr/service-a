package com.example.servicea.filter;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.emptyOrNullString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.not;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.example.servicea.support.WireMockTestResource;
import com.github.tomakehurst.wiremock.WireMockServer;

import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;

@QuarkusTest
@QuarkusTestResource(WireMockTestResource.class)
class CorrelationIdFilterTest {

    WireMockServer wireMock;

    @BeforeEach
    void stubServiceB() {
        wireMock.resetAll();
        wireMock.stubFor(get(urlPathEqualTo("/api/v1/info"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                {
                                  "service": "service-b",
                                  "message": "Hello from Service B",
                                  "timestamp": "2026-11-24T21:00:00Z"
                                }
                                """)));
    }

    @Test
    void echoesProvidedCorrelationId() {
        given()
                .header(CorrelationIdFilter.HEADER, "demo-correlation-1")
                .when().get("/api/v1/aggregate")
                .then()
                .statusCode(200)
                .header(CorrelationIdFilter.HEADER, equalTo("demo-correlation-1"));
    }

    @Test
    void generatesCorrelationIdWhenMissing() {
        given()
                .when().get("/api/v1/aggregate")
                .then()
                .statusCode(200)
                .header(CorrelationIdFilter.HEADER, not(emptyOrNullString()))
                .header(CorrelationIdFilter.HEADER,
                        matchesPattern("[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}"));
    }
}
