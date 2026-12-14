
package com.trippulse.storage;

import com.trippulse.exception.StorageException;
import com.trippulse.model.ApiResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class CsvDataStorageTest {

    @TempDir
    Path tempDir;

    private CsvDataStorage storage;

    @BeforeEach
    void setUp() {
        storage = new CsvDataStorage();
    }

    @Test
    void shouldSaveResultsToCsvFile() throws IOException, StorageException {
        Path file = tempDir.resolve("results.csv");

        ApiResult result = createResult("Open-Meteo");

        storage.save(List.of(result), file, false);

        String content = Files.readString(file);

        assertTrue(content.startsWith(
                "source,parameters,fetchedAt,data"
        ));
        assertTrue(content.contains("Open-Meteo"));
    }

    @Test
    void shouldReadSavedResults() throws IOException, StorageException {
        Path file = tempDir.resolve("results.csv");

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
    void shouldHandleCommasAndQuotesInCsvFields() throws IOException, StorageException {
        Path file = tempDir.resolve("results.csv");

        ApiResult original = new ApiResult(
                "Test, \"Source\"",
                Map.of("location", "New York, USA"),
                Instant.parse("2026-12-01T10:00:00Z"),
                Map.of("description", "Temperature is \"normal\", today")
        );

        storage.save(List.of(original), file, false);

        List<ApiResult> results = storage.read(file);

        assertEquals(1, results.size());

        ApiResult restored = results.get(0);

        assertEquals(original.getSource(), restored.getSource());
        assertEquals(original.getParameters(), restored.getParameters());
        assertEquals(original.getData(), restored.getData());
    }

    @Test
    void shouldAppendResultsToExistingFile() throws IOException, StorageException {
        Path file = tempDir.resolve("results.csv");

        ApiResult first = createResult("Open-Meteo");
        ApiResult second = createResult("Frankfurter");

        storage.save(List.of(first), file, false);
        storage.save(List.of(second), file, true);

        List<ApiResult> results = storage.read(file);

        assertEquals(2, results.size());
        assertEquals("Open-Meteo", results.get(0).getSource());
        assertEquals("Frankfurter", results.get(1).getSource());

        String content = Files.readString(file);

        assertEquals(
                1,
                content.lines()
                        .filter(line -> line.equals(
                                "source,parameters,fetchedAt,data"
                        ))
                        .count()
        );
    }

    @Test
    void shouldCreateParentDirectoriesWhenSaving() throws IOException, StorageException {
        Path file = tempDir.resolve("nested/folder/results.csv");

        storage.save(
                List.of(createResult("Open-Meteo")),
                file,
                false
        );

        assertTrue(Files.exists(file));
    }

    @Test
    void shouldReturnEmptyListWhenReadingEmptyFile() throws IOException, StorageException {
        Path file = tempDir.resolve("empty.csv");
        Files.createFile(file);

        List<ApiResult> results = storage.read(file);

        assertTrue(results.isEmpty());
    }

    @Test
    void shouldThrowExceptionWhenFileDoesNotExist() {
        Path file = tempDir.resolve("missing.csv");

        assertThrows(
                StorageException.class,
                () -> storage.read(file)
        );
    }

    @Test
    void shouldThrowExceptionWhenCsvHeaderIsInvalid() throws IOException {
        Path file = tempDir.resolve("invalid.csv");

        Files.writeString(file, "wrong,header\n");

        assertThrows(
                StorageException.class,
                () -> storage.read(file)
        );
    }

    @Test
    void shouldThrowExceptionWhenCsvRowIsMalformed() throws IOException {
        Path file = tempDir.resolve("malformed.csv");

        Files.writeString(
                file,
                "source,parameters,fetchedAt,data\n"
                        + "\"Open-Meteo\",\"{}\",\"2026-12-01T10:00:00Z\",\"{}\n"
        );

        assertThrows(
                StorageException.class,
                () -> storage.read(file)
        );
    }

    @Test
    void shouldThrowExceptionWhenJsonInsideCsvIsInvalid() throws IOException {
        Path file = tempDir.resolve("invalid-json.csv");

        Files.writeString(
                file,
                "source,parameters,fetchedAt,data\n"
                        + "\"Open-Meteo\",\"invalid-json\","
                        + "\"2026-12-01T10:00:00Z\",\"{}\"\n"
        );

        assertThrows(
                StorageException.class,
                () -> storage.read(file)
        );
    }

    private ApiResult createResult(String source) {
        return new ApiResult(
                source,
                Map.of("location", "Berlin"),
                Instant.parse("2026-12-01T10:00:00Z"),
                Map.of(
                        "temperature", 15.5,
                        "humidity", 70
                )
        );
    }
}
