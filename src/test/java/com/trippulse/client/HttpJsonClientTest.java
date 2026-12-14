
package com.trippulse.client;

import com.sun.net.httpserver.HttpServer;
import com.trippulse.exception.DataSourceException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class HttpJsonClientTest {

    private HttpServer server;
    private HttpJsonClient client;
    private String baseUrl;

    @BeforeEach
    void setUp() throws IOException {
        server = HttpServer.create(
                new InetSocketAddress("localhost", 0), 0
        );
        server.start();

        baseUrl = "http://localhost:" + server.getAddress().getPort();
        client = new HttpJsonClient();
    }

    @AfterEach
    void tearDown() {
        server.stop(0);
    }

    @Test
    void shouldGetJsonObject() throws Exception {
        server.createContext("/object", exchange -> {
            String response = """
                    {"city":"London","temperature":15}
                    """;

            exchange.sendResponseHeaders(200, response.length());
            exchange.getResponseBody().write(
                    response.getBytes(StandardCharsets.UTF_8)
            );
            exchange.close();
        });

        Map<String, Object> result = client.get(baseUrl + "/object");

        assertEquals("London", result.get("city"));
        assertEquals(15, result.get("temperature"));
    }

    @Test
    void shouldGetJsonList() throws Exception {
        server.createContext("/list", exchange -> {
            String response = """
                    [
                        {"name":"USD"},
                        {"name":"EUR"}
                    ]
                    """;

            byte[] body = response.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });

        List<Map<String, Object>> result =
                client.getList(baseUrl + "/list");

        assertEquals(2, result.size());
        assertEquals("USD", result.get(0).get("name"));
        assertEquals("EUR", result.get(1).get("name"));
    }

    @Test
    void shouldThrowExceptionWhenHttpStatusIsNot200() {
        server.createContext("/error", exchange -> {
            exchange.sendResponseHeaders(500, -1);
            exchange.close();
        });

        DataSourceException exception = assertThrows(
                DataSourceException.class,
                () -> client.get(baseUrl + "/error")
        );

        assertEquals(
                "HTTP request failed with status: 500",
                exception.getMessage()
        );
    }

    @Test
    void shouldThrowExceptionWhenJsonIsInvalid() {
        server.createContext("/invalid", exchange -> {
            String response = "{invalid json";

            byte[] body = response.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });

        DataSourceException exception = assertThrows(
                DataSourceException.class,
                () -> client.get(baseUrl + "/invalid")
        );

        assertEquals(
                "Failed to execute HTTP request or parse JSON",
                exception.getMessage()
        );

        assertNotNull(exception.getCause());
    }
}
