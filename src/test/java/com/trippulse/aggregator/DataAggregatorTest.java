package com.trippulse.aggregator;

import com.trippulse.exception.DataSourceException;
import com.trippulse.model.ApiResult;
import com.trippulse.model.SourceResult;
import com.trippulse.source.DataSource;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.*;

class DataAggregatorTest {

    @Test
    void shouldCollectResultsFromAllSuccessfulSources() throws DataSourceException{
        ExecutorService executor = Executors.newFixedThreadPool(3);

        try {
            DataAggregator aggregator = new DataAggregator(executor);

            DataSource firstSource = new TestDataSource("First");
            DataSource secondSource = new TestDataSource("Second");

            List<SourceResult> results = aggregator.collect(
                    List.of(firstSource, secondSource)
            );

            assertEquals(2, results.size());

            assertTrue(results.stream()
                    .allMatch(result -> result.getStatus().equals("SUCCESS")));

            assertTrue(results.stream()
                    .allMatch(result -> result.getResult() != null));

            assertTrue(results.stream()
                    .allMatch(result -> result.getError() == null));

        } finally {
            executor.shutdown();
        }
    }

    private static class TestDataSource implements DataSource {

        private final String sourceName;

        TestDataSource(String sourceName) {
            this.sourceName = sourceName;
        }

        @Override
        public String name() {
            return sourceName;
        }

        @Override
        public Map<String, String> defaultParameters() {
            return Map.of();
        }

        @Override
        public ApiResult fetch(Map<String, String> parameters) {
            return new ApiResult(
                    sourceName,
                    parameters,
                    Instant.now(),
                    Map.of("test", "data")
            );
        }
    }
}
