package com.trippulse.registry;

import com.trippulse.exception.DuplicateDataSourceException;
import com.trippulse.model.ApiResult;
import com.trippulse.source.DataSource;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class DataSourceRegistryTest {

    @Test
    void shouldFindRegisteredSource() throws Exception {
        DataSource source = new TestDataSource("Test API");
        DataSourceRegistry registry =
                new DataSourceRegistry(List.of(source));

        Optional<DataSource> result = registry.find("Test API");

        assertTrue(result.isPresent());
        assertSame(source, result.get());
    }

    @Test
    void shouldReturnEmptyWhenSourceDoesNotExist() throws Exception {
        DataSourceRegistry registry =
                new DataSourceRegistry(List.of());

        Optional<DataSource> result = registry.find("Unknown API");

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldThrowExceptionWhenDuplicateSourcesRegistered() {
        DataSource first = new TestDataSource("Test API");
        DataSource second = new TestDataSource("Test API");

        assertThrows(
                DuplicateDataSourceException.class,
                () -> new DataSourceRegistry(List.of(first, second))
        );
    }

    @Test
    void shouldReturnAllRegisteredSources() throws Exception {
        DataSource first = new TestDataSource("API 1");
        DataSource second = new TestDataSource("API 2");

        DataSourceRegistry registry =
                new DataSourceRegistry(List.of(first, second));

        List<DataSource> result = registry.getAll();

        assertEquals(2, result.size());
        assertSame(first, result.get(0));
        assertSame(second, result.get(1));
    }

    private static class TestDataSource implements DataSource {

        private final String name;

        TestDataSource(String name) {
            this.name = name;
        }

        @Override
        public String name() {
            return name;
        }

        @Override
        public Map<String, String> defaultParameters() {
            return Map.of();
        }

        @Override
        public ApiResult fetch(Map<String, String> parameters) {
            return null;
        }
    }
}
