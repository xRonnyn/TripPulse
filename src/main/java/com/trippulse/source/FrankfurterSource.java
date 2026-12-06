package com.trippulse.source;

import com.trippulse.client.HttpJsonClient;
import com.trippulse.model.ApiResult;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Map;

import com.trippulse.exception.DataSourceException;
import com.trippulse.exception.InvalidSourceParametersException;

public class FrankfurterSource implements DataSource {

    private static final String API_URL =
            "https://api.frankfurter.dev/v2/rates";

    private final HttpJsonClient httpJsonClient;

    public FrankfurterSource(HttpJsonClient httpJsonClient) {
        this.httpJsonClient = httpJsonClient;
    }

    @Override
    public String name() {
        return "Frankfurter";
    }

    @Override
    public Map<String, String> defaultParameters() {
        return Map.of(
                "base", "EUR",
                "quotes", "USD,GBP"
        );
    }

    @Override
    public ApiResult fetch(Map<String, String> parameters)
            throws DataSourceException {

        String base = parameters.get("base");
        String quotes = parameters.get("quotes");

        if (base == null || quotes == null) {
            throw new InvalidSourceParametersException(
                    "Base currency and quotes are required"
            );
        }

        String url = API_URL
                + "?base=" + encode(base)
                + "&quotes=" + encode(quotes)
                + "&expand=providers";

        List<Map<String, Object>> rates =
                httpJsonClient.getList(url);

        Map<String, Object> data = Map.of("rates", rates);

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