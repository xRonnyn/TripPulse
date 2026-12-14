
package com.trippulse.controller;

import com.trippulse.aggregator.DataAggregator;
import com.trippulse.dto.PollRequest;
import com.trippulse.model.ApiResult;
import com.trippulse.model.SourceResult;
import com.trippulse.registry.DataSourceRegistry;
import com.trippulse.source.DataSource;
import com.trippulse.storage.DataStorage;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class PollControllerTest {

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

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() throws Exception {
        when(source.name()).thenReturn("Open-Meteo");
        when(secondSource.name()).thenReturn("Frankfurter");

        DataSourceRegistry registry =
                new DataSourceRegistry(List.of(source, secondSource));

        PollController controller = new PollController(
                aggregator,
                registry,
                jsonStorage,
                csvStorage
        );

        mockMvc = MockMvcBuilders
                .standaloneSetup(controller)
                .build();
    }

    @Test
    void shouldSaveResultsToJson() throws Exception {
        ApiResult apiResult = mock(ApiResult.class);

        SourceResult result = new SourceResult(
                "Open-Meteo",
                "SUCCESS",
                apiResult,
                null
        );

        when(aggregator.collect(List.of(source)))
                .thenReturn(List.of(result));

        mockMvc.perform(post("/api/poll")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "sources": ["Open-Meteo"],
                                    "format": "json",
                                    "mode": "create"
                                }
                                """))
                .andExpect(status().isOk());

        verify(jsonStorage).save(
                List.of(apiResult),
                Path.of("data/results.json"),
                false
        );

        verifyNoInteractions(csvStorage);
    }

    @Test
    void shouldSaveResultsToCsv() throws Exception {
        ApiResult apiResult = mock(ApiResult.class);

        SourceResult result = new SourceResult(
                "Open-Meteo",
                "SUCCESS",
                apiResult,
                null
        );

        when(aggregator.collect(List.of(source)))
                .thenReturn(List.of(result));

        mockMvc.perform(post("/api/poll")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "sources": ["Open-Meteo"],
                                    "format": "csv",
                                    "mode": "create"
                                }
                                """))
                .andExpect(status().isOk());

        verify(csvStorage).save(
                List.of(apiResult),
                Path.of("data/results.csv"),
                false
        );

        verifyNoInteractions(jsonStorage);
    }

    @Test
    void shouldPassAppendModeToStorage() throws Exception {
        ApiResult apiResult = mock(ApiResult.class);

        SourceResult result = new SourceResult(
                "Open-Meteo",
                "SUCCESS",
                apiResult,
                null
        );

        when(aggregator.collect(List.of(source)))
                .thenReturn(List.of(result));

        mockMvc.perform(post("/api/poll")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "sources": ["Open-Meteo"],
                                    "format": "json",
                                    "mode": "append"
                                }
                                """))
                .andExpect(status().isOk());

        verify(jsonStorage).save(
                List.of(apiResult),
                Path.of("data/results.json"),
                true
        );
    }

    @Test
    void shouldReturnBadRequestWhenSourcesAreEmpty() throws Exception {
        mockMvc.perform(post("/api/poll")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "sources": [],
                                    "format": "json",
                                    "mode": "create"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(aggregator, jsonStorage, csvStorage);
    }

    @Test
    void shouldReturnBadRequestWhenFormatIsInvalid() throws Exception {
        mockMvc.perform(post("/api/poll")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "sources": ["Open-Meteo"],
                                    "format": "xml",
                                    "mode": "create"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(aggregator, jsonStorage, csvStorage);
    }

    @Test
    void shouldReturnBadRequestWhenModeIsInvalid() throws Exception {
        mockMvc.perform(post("/api/poll")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "sources": ["Open-Meteo"],
                                    "format": "json",
                                    "mode": "overwrite"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(aggregator, jsonStorage, csvStorage);
    }

    @Test
    void shouldReturnBadRequestWhenSourceIsUnknown() throws Exception {
        mockMvc.perform(post("/api/poll")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "sources": ["Unknown API"],
                                    "format": "json",
                                    "mode": "create"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(aggregator, jsonStorage, csvStorage);
    }

    @Test
    void shouldSaveOnlySuccessfulResults() throws Exception {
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

        mockMvc.perform(post("/api/poll")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "sources": ["Open-Meteo", "Frankfurter"],
                                    "format": "json",
                                    "mode": "create"
                                }
                                """))
                .andExpect(status().isOk());

        verify(jsonStorage).save(
                List.of(apiResult),
                Path.of("data/results.json"),
                false
        );
    }

    @Test
    void shouldSaveEmptyListWhenAllSourcesFail() throws Exception {
        SourceResult failedResult = new SourceResult(
                "Open-Meteo",
                "ERROR",
                null,
                "Connection failed"
        );

        when(aggregator.collect(List.of(source)))
                .thenReturn(List.of(failedResult));

        mockMvc.perform(post("/api/poll")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "sources": ["Open-Meteo"],
                                    "format": "json",
                                    "mode": "create"
                                }
                                """))
                .andExpect(status().isOk());

        verify(jsonStorage).save(
                List.of(),
                Path.of("data/results.json"),
                false
        );
    }
}