
package com.trippulse.cli;

import com.trippulse.aggregator.DataAggregator;
import com.trippulse.exception.TripPulseException;
import com.trippulse.model.ApiResult;
import com.trippulse.model.SourceResult;
import com.trippulse.registry.DataSourceRegistry;
import com.trippulse.source.DataSource;
import com.trippulse.storage.DataStorage;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CommandLineAppTest {

    @Mock
    private DataAggregator aggregator;

    @Mock
    private DataSource source;

    @Mock
    private DataSource secondSource;

    @Mock
    private DataStorage jsonStorage;

    @Mock
    private DataStorage csvStorage;

    private CommandLineApp app;
    private PrintStream originalOut;

    @BeforeEach
    void setUp() throws Exception {
        originalOut = System.out;

        when(source.name()).thenReturn("Open-Meteo");
        when(secondSource.name()).thenReturn("Frankfurter");

        DataSourceRegistry registry =
                new DataSourceRegistry(List.of(source, secondSource));

        app = new CommandLineApp(
                aggregator,
                registry,
                jsonStorage,
                csvStorage
        );
    }

    @AfterEach
    void restoreSystemOut() {
        System.setOut(originalOut);
    }

    private String runAndCapture(String... args) throws Exception {
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));

        try {
            app.run(args);
        } finally {
            System.setOut(originalOut);
        }

        return output.toString(StandardCharsets.UTF_8);
    }

    @Test
    void shouldPrintHelpWhenNoArgumentsProvided() throws Exception {
        String output = runAndCapture();

        assertTrue(output.contains("TripPulse commands"));
        assertTrue(output.contains("Poll APIs"));

        verifyNoInteractions(aggregator, jsonStorage, csvStorage);
    }

    @Test
    void shouldThrowExceptionForUnknownCommand() {
        assertThrows(
                TripPulseException.class,
                () -> app.run(new String[]{"unknown"})
        );
    }

    @Test
    void shouldThrowExceptionWhenRequiredOptionIsMissing() {
        assertThrows(
                TripPulseException.class,
                () -> app.run(new String[]{"poll", "--format", "json"})
        );

        verifyNoInteractions(aggregator, jsonStorage, csvStorage);
    }

    @Test
    void shouldThrowExceptionForUnknownOption() {
        assertThrows(
                TripPulseException.class,
                () -> app.run(new String[]{
                        "poll",
                        "--unknown", "value"
                })
        );
    }

    @Test
    void shouldThrowExceptionWhenModeIsInvalid() {
        assertThrows(
                TripPulseException.class,
                () -> app.run(new String[]{
                        "poll",
                        "--apis", "Open-Meteo",
                        "--format", "json",
                        "--mode", "overwrite"
                })
        );

        verifyNoInteractions(aggregator, jsonStorage, csvStorage);
    }

    @Test
    void shouldThrowExceptionWhenSourceIsUnknown() {
        assertThrows(
                TripPulseException.class,
                () -> app.run(new String[]{
                        "poll",
                        "--apis", "Unknown API",
                        "--format", "json",
                        "--mode", "create"
                })
        );

        verifyNoInteractions(aggregator, jsonStorage, csvStorage);
    }

    @Test
    void shouldPollAndSaveResultsToJson() throws Exception {
        ApiResult apiResult = mock(ApiResult.class);

        SourceResult result = new SourceResult(
                "Open-Meteo",
                "SUCCESS",
                apiResult,
                null
        );

        when(aggregator.collect(List.of(source)))
                .thenReturn(List.of(result));

        String output = runAndCapture(
                "poll",
                "--apis", "Open-Meteo",
                "--format", "json",
                "--mode", "create"
        );

        assertTrue(output.contains("Open-Meteo: SUCCESS"));
        assertTrue(output.contains("Successful: 1"));
        assertTrue(output.contains("Failed: 0"));

        verify(aggregator).collect(List.of(source));

        verify(jsonStorage).save(
                List.of(apiResult),
                Path.of("data/results.json"),
                false
        );

        verifyNoInteractions(csvStorage);
    }

    @Test
    void shouldPollAndSaveResultsToCsvInAppendMode() throws Exception {
        ApiResult apiResult = mock(ApiResult.class);

        SourceResult result = new SourceResult(
                "Open-Meteo",
                "SUCCESS",
                apiResult,
                null
        );

        when(aggregator.collect(List.of(source)))
                .thenReturn(List.of(result));

        runAndCapture(
                "poll",
                "--apis", "Open-Meteo",
                "--format", "csv",
                "--mode", "append"
        );

        verify(csvStorage).save(
                List.of(apiResult),
                Path.of("data/results.csv"),
                true
        );

        verifyNoInteractions(jsonStorage);
    }

    @Test
    void shouldSaveOnlySuccessfulResultsWhenOneSourceFails()
            throws Exception {

        ApiResult apiResult = mock(ApiResult.class);

        SourceResult successfulResult = new SourceResult(
                "Open-Meteo",
                "SUCCESS",
                apiResult,
                null
        );

        SourceResult failedResult = new SourceResult(
                "Frankfurter",
                "ERROR",
                null,
                "Connection failed"
        );

        when(aggregator.collect(List.of(source, secondSource)))
                .thenReturn(List.of(successfulResult, failedResult));

        String output = runAndCapture(
                "poll",
                "--apis", "Open-Meteo,Frankfurter",
                "--format", "json",
                "--mode", "create"
        );

        assertTrue(output.contains("Open-Meteo: SUCCESS"));
        assertTrue(output.contains("Frankfurter: ERROR"));
        assertTrue(output.contains("Error: Connection failed"));
        assertTrue(output.contains("Successful: 1"));
        assertTrue(output.contains("Failed: 1"));

        verify(jsonStorage).save(
                List.of(apiResult),
                Path.of("data/results.json"),
                false
        );
    }

    @Test
    void shouldReadAndFilterResultsBySource() throws Exception {
        ApiResult firstResult = mock(ApiResult.class);
        ApiResult secondResult = mock(ApiResult.class);

        when(firstResult.getSource()).thenReturn("Open-Meteo");
        when(firstResult.getFetchedAt()).thenReturn(Instant.parse("2026-01-01T10:00:00Z"));
        when(firstResult.getParameters()).thenReturn(java.util.Map.of());
        when(firstResult.getData()).thenReturn(java.util.Map.of());

        when(secondResult.getSource()).thenReturn("Frankfurter");

        when(jsonStorage.read(Path.of("data/results.json")))
                .thenReturn(List.of(firstResult, secondResult));

        String output = runAndCapture(
                "read",
                "--format", "json",
                "--source", "Open-Meteo"
        );

        assertTrue(output.contains("Source: Open-Meteo"));
        assertFalse(output.contains("Source: Frankfurter"));
        assertTrue(output.contains("Total results: 1"));

        verify(jsonStorage).read(Path.of("data/results.json"));
        verifyNoInteractions(csvStorage);
    }

    @Test
    void shouldPrintMessageWhenNoResultsFound() throws Exception {
        when(jsonStorage.read(Path.of("data/results.json")))
                .thenReturn(List.of());

        String output = runAndCapture(
                "read",
                "--format", "json"
        );

        assertTrue(output.contains("No results found."));
    }
}
