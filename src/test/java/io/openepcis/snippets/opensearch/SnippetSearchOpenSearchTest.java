package io.openepcis.snippets.opensearch;

import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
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
}
