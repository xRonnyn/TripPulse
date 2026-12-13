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
    @Test
    void shouldContinueCollectingWhenOneSourceFails() throws DataSourceException {
        ExecutorService executor = Executors.newFixedThreadPool(3);

        try {
            DataAggregator aggregator = new DataAggregator(executor);

            DataSource successfulSource = new TestDataSource("Successful");
            DataSource failingSource = new FailingDataSource("Failing");

            List<SourceResult> results = aggregator.collect(
                    List.of(successfulSource, failingSource)
            );

            assertEquals(2, results.size());

            SourceResult successResult = results.stream()
                    .filter(result -> result.getSource().equals("Successful"))
                    .findFirst()
                    .orElseThrow();

            SourceResult errorResult = results.stream()
                    .filter(result -> result.getSource().equals("Failing"))
                    .findFirst()
                    .orElseThrow();

            assertEquals("SUCCESS", successResult.getStatus());
            assertNotNull(successResult.getResult());
            assertNull(successResult.getError());

            assertEquals("ERROR", errorResult.getStatus());
            assertNull(errorResult.getResult());
            assertEquals("Test API failure", errorResult.getError());

        } finally {
            executor.shutdown();
        }
    }
    @Test
    void shouldReturnEmptyListWhenNoSourcesProvided() throws DataSourceException {
        ExecutorService executor = Executors.newFixedThreadPool(3);

        try {
            DataAggregator aggregator = new DataAggregator(executor);

            List<SourceResult> results = aggregator.collect(List.of());

            assertNotNull(results);
            assertTrue(results.isEmpty());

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
    private static class FailingDataSource implements DataSource {

        private final String sourceName;

        FailingDataSource(String sourceName) {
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
        public ApiResult fetch(Map<String, String> parameters) throws DataSourceException{
            throw new DataSourceException("Test API failure");
        }
    }
}
