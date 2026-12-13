
package com.trippulse.aggregator;

import com.trippulse.model.ApiResult;
import com.trippulse.model.SourceResult;
import com.trippulse.source.DataSource;
import com.trippulse.exception.DataSourceException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

public class DataAggregator {

    private final ExecutorService executorService;

    public DataAggregator(ExecutorService executorService) {
        this.executorService = executorService;
    }

    public List<SourceResult> collect(List<DataSource> sources)
            throws DataSourceException {

        List<Future<SourceResult>> futures = new ArrayList<>();

        for (DataSource source : sources) {
            Map<String, String> parameters = source.defaultParameters();

            Future<SourceResult> future = executorService.submit(() -> {
                try {
                    ApiResult result = source.fetch(parameters);

                    return new SourceResult(
                            source.name(),
                            "SUCCESS",
                            result,
                            null
                    );

                } catch (DataSourceException e) {
                    return new SourceResult(
                            source.name(),
                            "ERROR",
                            null,
                            e.getMessage()
                    );
                }
            });

            futures.add(future);
        }

        List<SourceResult> results = new ArrayList<>();

        for (Future<SourceResult> future : futures) {
            try {
                results.add(future.get());

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();

                throw new DataSourceException(
                        "Data collection was interrupted", e
                );

            } catch (ExecutionException e) {
                throw new DataSourceException(
                        "Unexpected error during data collection",
                        e.getCause()
                );
            }
        }

        return results;
    }
}
