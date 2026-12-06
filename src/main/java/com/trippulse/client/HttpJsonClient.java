package com.trippulse.client;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;
import java.util.List;

import com.trippulse.exception.DataSourceException;

public class HttpJsonClient {

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public HttpJsonClient() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();

        this.objectMapper = new ObjectMapper();
    }


    public Map<String, Object> get(String url)
            throws DataSourceException {

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(20))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() != 200) {
                throw new DataSourceException(
                        "HTTP request failed with status: "
                                + response.statusCode()
                );
            }

            return objectMapper.readValue(
                    response.body(),
                    new TypeReference<>() {}
            );

        } catch (IOException e) {
            throw new DataSourceException(
                    "Failed to execute HTTP request or parse JSON",
                    e
            );

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();

            throw new DataSourceException(
                    "HTTP request was interrupted",
                    e
            );
        }
    }


    public List<Map<String, Object>> getList(String url)
            throws DataSourceException {

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(20))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() != 200) {
                throw new DataSourceException(
                        "HTTP request failed with status: "
                                + response.statusCode()
                );
            }

            return objectMapper.readValue(
                    response.body(),
                    new TypeReference<>() {}
            );

        } catch (IOException e) {
            throw new DataSourceException(
                    "Failed to execute HTTP request or parse JSON",
                    e
            );

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();

            throw new DataSourceException(
                    "HTTP request was interrupted",
                    e
            );
        }
    }

}
