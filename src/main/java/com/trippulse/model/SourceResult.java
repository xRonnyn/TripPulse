
package com.trippulse.model;

public class SourceResult {

    private final String source;
    private final String status;
    private final ApiResult result;
    private final String error;

    public SourceResult(
            String source,
            String status,
            ApiResult result,
            String error
    ) {
        this.source = source;
        this.status = status;
        this.result = result;
        this.error = error;
    }

    public String getSource() {
        return source;
    }

    public String getStatus() {
        return status;
    }

    public ApiResult getResult() {
        return result;
    }

    public String getError() {
        return error;
    }
}
