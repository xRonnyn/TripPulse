package com.trippulse.source;

import com.trippulse.client.HttpJsonClient;
import com.trippulse.model.ApiResult;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Map;

import com.trippulse.exception.DataSourceException;

public class NasaEonetSource implements DataSource {
    private static final String API_URL =
            "https://eonet.gsfc.nasa.gov/api/v3/events";

    private final HttpJsonClient httpJsonClient;

    public NasaEonetSource(HttpJsonClient httpJsonClient) {
        this.httpJsonClient = httpJsonClient;
    }

    @Override
    public String name() {
        return "NASA EONET";
    }

    @Override
    public Map<String, String> defaultParameters() {
        return Map.of(
                "status", "open",
                "limit", "5",
                "days", "30",
                "category", "wildfires"
        );
    }

    @Override
    public ApiResult fetch(Map<String, String> parameters)
            throws DataSourceException {

        String status = parameters.getOrDefault("status", "open");
        String limit = parameters.getOrDefault("limit", "20");
        String days = parameters.getOrDefault("days", "30");
        String category = parameters.get("category");

        String url = API_URL
                + "?status=" + encode(status)
                + "&limit=" + encode(limit)
                + "&days=" + encode(days);

        if (category != null && !category.isBlank()) {
            url += "&category=" + encode(category);
        }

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
