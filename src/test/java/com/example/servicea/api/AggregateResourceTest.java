package com.example.servicea.api;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.example.servicea.filter.CorrelationIdFilter;
import com.example.servicea.support.WireMockTestResource;
import com.github.tomakehurst.wiremock.WireMockServer;

import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.common.http.TestHTTPEndpoint;
import io.quarkus.test.junit.QuarkusTest;

@QuarkusTest
@QuarkusTestResource(WireMockTestResource.class)
@TestHTTPEndpoint(AggregateResource.class)
class AggregateResourceTest {

    WireMockServer wireMock;

    @BeforeEach
    void resetStubs() {
        wireMock.resetAll();
    }

    @Test
    void aggregateCombinesServiceBInfoResponse() {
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

        given()
                .header(CorrelationIdFilter.HEADER, "agg-test-1")
                .when().get()
                .then()
                .statusCode(200)
                .header(CorrelationIdFilter.HEADER, is("agg-test-1"))
                .body("service", is("service-a"))
                .body("message", is("Hello from Service A"))
                .body("serviceB.service", is("service-b"))
                .body("serviceB.message", is("Hello from Service B"))
                .body("serviceB.timestamp", notNullValue());

        wireMock.verify(getRequestedFor(urlEqualTo("/api/v1/info"))
                .withHeader(CorrelationIdFilter.HEADER, equalTo("agg-test-1")));
    }

    @Test
    void aggregateReturns503WhenServiceBUnavailable() {
        wireMock.stubFor(get(urlPathEqualTo("/api/v1/info"))
                .willReturn(aResponse().withStatus(500)));

        given()
                .when().get()
                .then()
                .statusCode(503)
                .body("error", is("SERVICE_B_UNAVAILABLE"))
                .body("message", is("Service B did not respond successfully"));
    }

    @Test
    void aggregateReturns503WhenServiceBTimesOut() {
        wireMock.stubFor(get(urlPathEqualTo("/api/v1/info"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withFixedDelay(2500)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                {
                                  "service": "service-b",
                                  "message": "too late",
                                  "timestamp": "2026-11-24T21:00:00Z"
                                }
                                """)));

        given()
                .when().get()
                .then()
                .statusCode(503)
                .body("error", is("SERVICE_B_UNAVAILABLE"));
    }
}
