
package com.trippulse.aggregator;

import com.trippulse.model.ApiResult;
import com.trippulse.source.DataSource;
import com.trippulse.exception.DataSourceException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DataAggregator {

    public List<ApiResult> collect(List<DataSource> sources)
            throws DataSourceException {

        List<ApiResult> results = new ArrayList<>();

        for (DataSource source : sources) {
            Map<String, String> parameters = source.defaultParameters();

            ApiResult result = source.fetch(parameters);
            results.add(result);
        }

        return results;
    }
}
