package com.trippulse.storage;

import com.trippulse.exception.StorageException;
import com.trippulse.model.ApiResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class JsonDataStorageTest {

    @TempDir
    Path tempDir;

    private JsonDataStorage storage;

    @BeforeEach
    void setUp() {
        storage = new JsonDataStorage();
    }

    @Test
    void shouldSaveResultsToJsonFile() throws StorageException {
        Path file = tempDir.resolve("results.json");

        ApiResult result = createResult("Open-Meteo");

        storage.save(List.of(result), file, false);

        assertTrue(Files.exists(file));
    }

    @Test
    void shouldReadSavedResults() throws StorageException {
        Path file = tempDir.resolve("results.json");

        ApiResult original = createResult("Open-Meteo");

        storage.save(List.of(original), file, false);

        List<ApiResult> results = storage.read(file);

        assertEquals(1, results.size());

        ApiResult restored = results.get(0);

        assertEquals(original.getSource(), restored.getSource());
        assertEquals(original.getParameters(), restored.getParameters());
        assertEquals(original.getFetchedAt(), restored.getFetchedAt());
        assertEquals(original.getData(), restored.getData());
    }

    @Test
    void shouldAppendResultsToExistingFile() throws StorageException {
        Path file = tempDir.resolve("results.json");

        ApiResult first = createResult("Open-Meteo");
        ApiResult second = createResult("Frankfurter");

        storage.save(List.of(first), file, false);
        storage.save(List.of(second), file, true);

        List<ApiResult> results = storage.read(file);

        assertEquals(2, results.size());
        assertEquals("Open-Meteo", results.get(0).getSource());
        assertEquals("Frankfurter", results.get(1).getSource());
    }

    @Test
    void shouldCreateParentDirectoriesWhenSaving()
            throws StorageException {

        Path file = tempDir.resolve("nested/data/results.json");

        storage.save(
                List.of(createResult("Open-Meteo")),
                file,
                false
        );

        assertTrue(Files.exists(file));
    }

    @Test
    void shouldThrowExceptionWhenFileDoesNotExist() {
        Path file = tempDir.resolve("missing.json");

        assertThrows(
                StorageException.class,
                () -> storage.read(file)
        );
    }

    @Test
    void shouldThrowExceptionWhenJsonIsInvalid() throws Exception {
        Path file = tempDir.resolve("invalid.json");

        Files.writeString(file, "{ invalid json }");

        assertThrows(
                StorageException.class,
                () -> storage.read(file)
        );
    }

    private ApiResult createResult(String source) {
        return new ApiResult(
                source,
                Map.of("parameter", "value"),
                Instant.parse("2026-12-14T10:00:00Z"),
                Map.of(
                        "temperature", 15.5,
                        "humidity", 70
                )
        );
    }
}
