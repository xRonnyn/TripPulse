package com.trippulse.source;

import com.trippulse.client.HttpJsonClient;
import com.trippulse.model.ApiResult;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Map;

import com.trippulse.exception.DataSourceException;
import com.trippulse.exception.InvalidSourceParametersException;

public class OpenMeteoSource implements DataSource {

    private static final String API_URL =
            "https://api.open-meteo.com/v1/forecast";

    private static final String WEATHER_FIELDS =
            "temperature_2m,relative_humidity_2m,apparent_temperature,"
                    + "wind_speed_10m,weather_code";

    private final HttpJsonClient httpJsonClient;

    public OpenMeteoSource(HttpJsonClient httpJsonClient) {
        this.httpJsonClient = httpJsonClient;
    }

    @Override
    public String name() {
        return "Open-Meteo";
    }

    @Override
    public Map<String, String> defaultParameters() {
        return Map.of(
                "latitude", "59.9343",
                "longitude", "30.3351"
        );
    }

    @Override
    public ApiResult fetch(Map<String, String> parameters)
            throws DataSourceException {

        String latitude = parameters.get("latitude");
        String longitude = parameters.get("longitude");

        if (latitude == null || longitude == null) {
            throw new InvalidSourceParametersException(
                    "Latitude and longitude are required"
            );
        }

        String url = API_URL
                + "?latitude=" + encode(latitude)
                + "&longitude=" + encode(longitude)
                + "&current=" + WEATHER_FIELDS;

        Map<String, Object> data = httpJsonClient.get(url);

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