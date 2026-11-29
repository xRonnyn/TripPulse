
package com.trippulse.aggregator;

import com.trippulse.model.ApiResult;
import com.trippulse.registry.DataSourceRegistry;
import com.trippulse.source.DataSource;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DataAggregator {
    private final DataSourceRegistry registry;

    public DataAggregator(DataSourceRegistry registry) {
        this.registry = registry;
    }

    public List<ApiResult> collect(
            Map<String, Map<String, String>> parametersBySource
    ) throws IOException, InterruptedException {

        List<ApiResult> results = new ArrayList<>();

        for (Map.Entry<String, Map<String, String>> entry
                : parametersBySource.entrySet()) {

            String sourceName = entry.getKey();
            Map<String, String> parameters = entry.getValue();

            DataSource source = registry.find(sourceName)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Unknown data source: " + sourceName
                    ));

            ApiResult result = source.fetch(parameters);
            results.add(result);
        }

        return results;
    }
}
