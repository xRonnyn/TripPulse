
package com.trippulse.controller;

import com.trippulse.aggregator.DataAggregator;
import com.trippulse.dto.PollRequest;
import com.trippulse.exception.DataSourceException;
import com.trippulse.exception.StorageException;
import com.trippulse.model.ApiResult;
import com.trippulse.registry.DataSourceRegistry;
import com.trippulse.source.DataSource;
import com.trippulse.storage.DataStorage;
import com.trippulse.model.SourceResult;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api")
public class PollController {

    private final DataAggregator aggregator;
    private final DataSourceRegistry registry;
    private final DataStorage jsonStorage;
    private final DataStorage csvStorage;

    public PollController(
            DataAggregator aggregator,
            DataSourceRegistry registry,
            @Qualifier("jsonDataStorage") DataStorage jsonStorage,
            @Qualifier("csvDataStorage") DataStorage csvStorage
    ) {
        this.aggregator = aggregator;
        this.registry = registry;
        this.jsonStorage = jsonStorage;
        this.csvStorage = csvStorage;
    }

    @PostMapping("/poll")
    public List<SourceResult> poll(@RequestBody PollRequest request)
            throws DataSourceException, StorageException {

        if (request.getSources() == null || request.getSources().isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "At least one API must be specified"
            );
        }

        if (request.getFormat() == null ||
                (!request.getFormat().equalsIgnoreCase("json") &&
                        !request.getFormat().equalsIgnoreCase("csv"))) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Format must be 'json' or 'csv'"
            );
        }

        if (request.getMode() == null ||
                (!request.getMode().equalsIgnoreCase("create") &&
                        !request.getMode().equalsIgnoreCase("append"))) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Mode must be 'create' or 'append'"
            );
        }

        List<DataSource> sources = new ArrayList<>();

        for (String name : request.getSources()) {
            DataSource source = registry.find(name)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Unknown data source: " + name
                    ));

            sources.add(source);
        }

        List<SourceResult> sourceResults = aggregator.collect(sources);

        List<ApiResult> successfulResults = new ArrayList<>();

        for (SourceResult sourceResult : sourceResults) {
            if (sourceResult.getResult() != null) {
                successfulResults.add(sourceResult.getResult());
            }
        }

        String format = request.getFormat().toLowerCase();
        DataStorage storage = format.equals("json") ? jsonStorage : csvStorage;
        Path file = format.equals("json")
                ? Path.of("data/results.json")
                : Path.of("data/results.csv");

        storage.save(
                successfulResults,
                file,
                request.getMode().equalsIgnoreCase("append")
        );

        return sourceResults;
    }
}
