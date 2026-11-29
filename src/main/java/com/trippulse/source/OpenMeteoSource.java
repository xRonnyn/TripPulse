package com.trippulse.source;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.trippulse.model.ApiResult;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;

public class OpenMeteoSource implements DataSource {

    private static final String API_URL =
            "https://api.open-meteo.com/v1/forecast";

    private static final String WEATHER_FIELDS =
            "temperature_2m,relative_humidity_2m,apparent_temperature,"
                    + "wind_speed_10m,weather_code";

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public OpenMeteoSource() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();

        this.objectMapper = new ObjectMapper();
    }

    @Override
    public String name() {
        return "Open-Meteo";
    }

    @Override
    public ApiResult fetch(Map<String, String> parameters)
            throws IOException, InterruptedException {

        String latitude = parameters.get("latitude");
        String longitude = parameters.get("longitude");

        if (latitude == null || longitude == null) {
            throw new IllegalArgumentException(
                    "Latitude and longitude are required"
            );
        }

        String url = API_URL
                + "?latitude=" + encode(latitude)
                + "&longitude=" + encode(longitude)
                + "&current=" + WEATHER_FIELDS;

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
            throw new IOException(
                    "Open-Meteo returned HTTP status: "
                            + response.statusCode()
            );
        }

        Map<String, Object> data = objectMapper.readValue(
                response.body(),
                new TypeReference<>() {}
        );

        return new ApiResult(
                name(),
                parameters,
                Instant.now(),
                data
        );
    }

    private String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}