package io.openepcis.snippets.opensearch;

import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

/**
 * Searches against a real OpenSearch. Fails when the OpenSearch client cannot
 * be created, for example when no transport provider is on the classpath.
 */
@QuarkusTest
@QuarkusTestResource(value = OpenSearchTestResource.class, restrictToAnnotatedClass = true)
class SnippetSearchOpenSearchTest {

    @Test
    void publicSearchAnswersFromOpenSearch() {
        given()
                .queryParam("searchText", "epcis")
                .when().get("/snippet")
                .then()
                .statusCode(200)
                .body("$", notNullValue());
    }

    @Test
    void writeWithoutTokenIsRejected() {
        given()
                .contentType("application/json")
                .body("{}")
                .when().post("/snippet")
                .then()
                .statusCode(401);
    }

    private static final String WEB_ORIGIN = "https://profile-checker.openepcis.io";

    @Test
    void corsPreflightIsAnsweredForTheWebApp() {
        given()
                .header("Origin", WEB_ORIGIN)
                .header("Access-Control-Request-Method", "GET")
                .when().options("/snippet")
                .then()
                .statusCode(200)
                .header("Access-Control-Allow-Origin", equalTo(WEB_ORIGIN));
    }

    @Test
    void searchCarriesCorsHeader() {
        given()
                .header("Origin", WEB_ORIGIN)
                .when().get("/snippet")
                .then()
                .statusCode(200)
                .header("Access-Control-Allow-Origin", equalTo(WEB_ORIGIN));
    }
}
