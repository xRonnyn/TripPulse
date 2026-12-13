
package com.trippulse.cli;

import com.trippulse.aggregator.DataAggregator;
import com.trippulse.model.ApiResult;
import com.trippulse.registry.DataSourceRegistry;
import com.trippulse.storage.DataStorage;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import com.trippulse.source.DataSource;

import com.trippulse.exception.TripPulseException;
import com.trippulse.exception.DataSourceException;
import com.trippulse.exception.StorageException;
import com.trippulse.exception.UnknownDataSourceException;
import com.trippulse.exception.CommandLineException;
import com.trippulse.model.SourceResult;

public class CommandLineApp {
    private final DataAggregator aggregator;
    private final DataSourceRegistry registry;
    private final DataStorage jsonStorage;
    private final DataStorage csvStorage;

    public CommandLineApp(
            DataAggregator aggregator,
            DataSourceRegistry registry,
            DataStorage jsonStorage,
            DataStorage csvStorage
    ) {
        this.aggregator = aggregator;
        this.registry = registry;
        this.jsonStorage = jsonStorage;
        this.csvStorage = csvStorage;
    }

    public void run(String[] args)
            throws TripPulseException {
        if (args.length == 0) {
            printHelp();
            return;
        }

        Map<String, String> options = parseOptions(args);

        switch (args[0]) {
            case "poll" -> poll(options);
            case "read" -> read(options);
            case "help" -> printHelp();
            default -> throw new CommandLineException(
                    "Unknown command: " + args[0]
            );
        }
    }

    private void poll(Map<String, String> options)
            throws DataSourceException, StorageException, UnknownDataSourceException, CommandLineException {
        String apiList = requireOption(options, "apis");
        String format = requireOption(options, "format");
        String mode = requireOption(options, "mode");

        if (!mode.equals("create") && !mode.equals("append")) {
            throw new CommandLineException(
                    "Mode must be 'create' or 'append'"
            );
        }

        DataStorage storage = getStorage(format);
        Path file = getFilePath(format);


        List<DataSource> sources = new ArrayList<>();

        for (String name : apiList.split(",")) {
            String sourceName = name.trim();

            if (sourceName.isEmpty()) {
                continue;
            }

            DataSource source = registry.find(sourceName)
                    .orElseThrow(() -> new UnknownDataSourceException(
                            "Unknown data source: " + sourceName
                    ));

            sources.add(source);
        }

        if (sources.isEmpty()) {
            throw new CommandLineException(
                    "At least one API must be specified"
            );
        }

        List<SourceResult> sourceResults = aggregator.collect(sources);

        List<ApiResult> successfulResults = new ArrayList<>();

        for (SourceResult sourceResult : sourceResults) {
            System.out.println(
                    sourceResult.getSource() + ": " + sourceResult.getStatus()
            );

            if (sourceResult.getResult() != null) {
                successfulResults.add(sourceResult.getResult());
            }

            if (sourceResult.getError() != null) {
                System.out.println("Error: " + sourceResult.getError());
            }
        }

        storage.save(
                successfulResults,
                file,
                mode.equals("append")
        );

        System.out.println("Successful: " + successfulResults.size());
        System.out.println("Failed: " +
                (sourceResults.size() - successfulResults.size()));
        System.out.println("Saved to: " + file);
    }

    private void read(Map<String, String> options)
            throws StorageException, CommandLineException {
        String format = requireOption(options, "format");
        String sourceFilter = options.get("source");

        DataStorage storage = getStorage(format);
        Path file = getFilePath(format);

        List<ApiResult> results = storage.read(file);

        if (sourceFilter != null) {
            results = results.stream()
                    .filter(result ->
                            result.getSource().equals(sourceFilter))
                    .toList();
        }

        if (results.isEmpty()) {
            System.out.println("No results found.");
            return;
        }

        for (ApiResult result : results) {
            System.out.println("\nSource: " + result.getSource());
            System.out.println("Fetched at: " + result.getFetchedAt());
            System.out.println("Parameters: " + result.getParameters());
            System.out.println("Data: " + result.getData());
        }

        System.out.println("\nTotal results: " + results.size());
    }


    private DataStorage getStorage(String format) throws CommandLineException {
        return switch (format.toLowerCase()) {
            case "json" -> jsonStorage;
            case "csv" -> csvStorage;
            default -> throw new CommandLineException(
                    "Format must be 'json' or 'csv'"
            );
        };
    }

    private Path getFilePath(String format) throws CommandLineException{
        return switch (format.toLowerCase()) {
            case "json" -> Path.of("data/results.json");
            case "csv" -> Path.of("data/results.csv");
            default -> throw new CommandLineException(
                    "Format must be 'json' or 'csv'"
            );
        };
    }

    private String requireOption(
            Map<String, String> options,
            String name
    ) throws CommandLineException{
        String value = options.get(name);

        if (value == null || value.isBlank()) {
            throw new CommandLineException(
                    "Missing required option: --" + name
            );
        }

        return value;
    }


    private Map<String, String> parseOptions(String[] args) throws CommandLineException{
        Map<String, String> options = new LinkedHashMap<>();

        for (int i = 1; i < args.length; i += 2) {
            String argument = args[i];

            if (!argument.startsWith("--")) {
                throw new CommandLineException(
                        "Expected an option, got: " + argument
                );
            }

            String name = argument.substring(2);

            if (!List.of("apis", "format", "mode", "source").contains(name)) {
                throw new CommandLineException(
                        "Unknown option: " + argument
                );
            }

            if (i + 1 >= args.length) {
                throw new CommandLineException(
                        "Missing value for " + argument
                );
            }

            String value = args[i + 1];

            if (options.putIfAbsent(name, value) != null) {
                throw new CommandLineException(
                        "Duplicate option: " + argument
                );
            }
        }

        return options;
    }


    private void printHelp() {
        System.out.println("""
                TripPulse commands:

                Poll APIs:
                  poll --apis <names> --format <json|csv> --mode <create|append>

                Read saved data:
                  read --format <json|csv> [--source <API name>]

                Show help:
                  help

                Available APIs:
                  Open-Meteo
                  Frankfurter
                  NASA EONET
                """);
    }
}
