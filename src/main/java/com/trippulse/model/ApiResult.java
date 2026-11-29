package com.trippulse.model;

import java.time.Instant;
import java.util.Map;

public class ApiResult {
    private final String source;
    private final Map<String, String> parameters;
    private final Instant fetchedAt;
    private final Map<String, Object> data;

    public ApiResult(
            String source,
            Map<String, String> parameters,
            Instant fetchedAt,
            Map<String, Object> data
    ) {
        this.source = source;
        this.parameters = parameters;
        this.fetchedAt = fetchedAt;
        this.data = data;
    }

    public String getSource() {
        return source;
    }

    public Map<String, String> getParameters() {
        return parameters;
    }

    public Instant getFetchedAt() {
        return fetchedAt;
    }

    public Map<String, Object> getData() {
        return data;
    }
}