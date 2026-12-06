package com.example.war;

import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifies the deployed WAR end to end: the server-side query and the
 * typesafe client proxy round trip ({@code greeting} calls {@code hello}
 * via the injected {@code HelloApi}).
 */
class GraphQLIT {

    private static final URI ENDPOINT = URI.create("http://localhost:8080/graphql");
    private static final HttpClient CLIENT = HttpClient.newHttpClient();

    @Test
    void hello() throws Exception {
        var response = query("{hello}");

        assertEquals(200, response.statusCode(), response.body());
        assertTrue(response.body().contains("\"hello\":\"Hello\""), response.body());
    }

    @Test
    void greetingViaTypesafeClientProxy() throws Exception {
        var response = query("{greeting}");

        assertEquals(200, response.statusCode(), response.body());
        assertTrue(response.body().contains("\"greeting\":\"Hello, World!\""), response.body());
    }

    private static HttpResponse<String> query(String gql) throws Exception {
        var request = HttpRequest.newBuilder(ENDPOINT)
                .timeout(Duration.ofSeconds(10))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString("{\"query\":\"" + gql + "\"}"))
                .build();
        return CLIENT.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
