
package com.trippulse.cli;

import com.trippulse.aggregator.DataAggregator;
import com.trippulse.model.ApiResult;
import com.trippulse.registry.DataSourceRegistry;
import com.trippulse.storage.CsvDataStorage;
import com.trippulse.storage.DataStorage;
import com.trippulse.storage.JsonDataStorage;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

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

    public void run(String[] args) throws Exception {
        if (args.length == 0) {
            printHelp();
            return;
        }

        Map<String, String> options = parseOptions(args);

        switch (args[0]) {
            case "poll" -> poll(options);
            case "read" -> read(options);
            case "help" -> printHelp();
            default -> throw new IllegalArgumentException(
                    "Unknown command: " + args[0]
            );
        }
    }

    private void poll(Map<String, String> options) throws Exception {
        String apiList = requireOption(options, "apis");
        String format = requireOption(options, "format");
        String mode = requireOption(options, "mode");

        if (!mode.equals("create") && !mode.equals("append")) {
            throw new IllegalArgumentException(
                    "Mode must be 'create' or 'append'"
            );
        }

        DataStorage storage = getStorage(format);
        Path file = getFilePath(format);

        Map<String, Map<String, String>> parametersBySource =
                new LinkedHashMap<>();

        for (String name : apiList.split(",")) {
            String sourceName = name.trim();

            if (sourceName.isEmpty()) {
                continue;
            }

            if (registry.find(sourceName).isEmpty()) {
                throw new IllegalArgumentException(
                        "Unknown data source: " + sourceName
                );
            }

            parametersBySource.put(
                    sourceName,
                    getDefaultParameters(sourceName)
            );
        }

        if (parametersBySource.isEmpty()) {
            throw new IllegalArgumentException(
                    "At least one API must be specified"
            );
        }

        List<ApiResult> results =
                aggregator.collect(parametersBySource);

        storage.save(results, file, mode.equals("append"));

        System.out.println("Collected: " + results.size());
        System.out.println("Saved to: " + file);
    }

    private void read(Map<String, String> options) throws Exception {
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

    private Map<String, String> getDefaultParameters(String sourceName) {
        return switch (sourceName) {
            case "Open-Meteo" -> Map.of(
                    "latitude", "59.9343",
                    "longitude", "30.3351"
            );
            case "Frankfurter" -> Map.of(
                    "base", "EUR",
                    "quotes", "USD,GBP"
            );
            case "NASA EONET" -> Map.of(
                    "status", "open",
                    "limit", "5",
                    "days", "30",
                    "category", "wildfires"
            );
            default -> throw new IllegalArgumentException(
                    "No default parameters for: " + sourceName
            );
        };
    }

    private DataStorage getStorage(String format) {
        return switch (format.toLowerCase()) {
            case "json" -> jsonStorage;
            case "csv" -> csvStorage;
            default -> throw new IllegalArgumentException(
                    "Format must be 'json' or 'csv'"
            );
        };
    }

    private Path getFilePath(String format) {
        return switch (format.toLowerCase()) {
            case "json" -> Path.of("data/results.json");
            case "csv" -> Path.of("data/results.csv");
            default -> throw new IllegalArgumentException(
                    "Format must be 'json' or 'csv'"
            );
        };
    }

    private String requireOption(
            Map<String, String> options,
            String name
    ) {
        String value = options.get(name);

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    "Missing required option: --" + name
            );
        }

        return value;
    }

    private Map<String, String> parseOptions(String[] args) {
        Map<String, String> options = new LinkedHashMap<>();

        for (int i = 1; i < args.length; i += 2) {
            String argument = args[i];

            if (!argument.startsWith("--")) {
                throw new IllegalArgumentException(
                        "Expected an option, got: " + argument
                );
            }

            if (i + 1 >= args.length) {
                throw new IllegalArgumentException(
                        "Missing value for " + argument
                );
            }

            String name = argument.substring(2);
            String value = args[i + 1];

            if (options.putIfAbsent(name, value) != null) {
                throw new IllegalArgumentException(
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
