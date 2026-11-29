
package com.trippulse;

import com.trippulse.aggregator.DataAggregator;
import com.trippulse.client.HttpJsonClient;
import com.trippulse.model.ApiResult;
import com.trippulse.registry.DataSourceRegistry;
import com.trippulse.source.FrankfurterSource;
import com.trippulse.source.NasaEonetSource;
import com.trippulse.source.OpenMeteoSource;
import com.trippulse.storage.CsvDataStorage;
import com.trippulse.storage.DataStorage;
import com.trippulse.storage.JsonDataStorage;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public class Main {
    public static void main(String[] args)
            throws Exception {

        HttpJsonClient httpJsonClient = new HttpJsonClient();

        DataSourceRegistry registry = new DataSourceRegistry(
                List.of(
                        new OpenMeteoSource(httpJsonClient),
                        new FrankfurterSource(httpJsonClient),
                        new NasaEonetSource(httpJsonClient)
                )
        );

        DataAggregator aggregator = new DataAggregator(registry);

        Map<String, Map<String, String>> parametersBySource = Map.of(
                "Open-Meteo", Map.of(
                        "latitude", "59.9343",
                        "longitude", "30.3351"
                ),
                "Frankfurter", Map.of(
                        "base", "EUR",
                        "quotes", "USD,GBP"
                ),
                "NASA EONET", Map.of(
                        "status", "open",
                        "limit", "5",
                        "days", "30",
                        "category", "wildfires"
                )
        );

        List<ApiResult> results =
                aggregator.collect(parametersBySource);

        DataStorage jsonStorage = new JsonDataStorage();
        DataStorage csvStorage = new CsvDataStorage();

        Path jsonFile = Path.of("data/results.json");
        Path csvFile = Path.of("data/results.csv");

        jsonStorage.save(results, jsonFile, false);
        csvStorage.save(results, csvFile, false);

        List<ApiResult> jsonResults = jsonStorage.read(jsonFile);
        List<ApiResult> csvResults = csvStorage.read(csvFile);

        System.out.println("Collected: " + results.size());
        System.out.println("Read from JSON: " + jsonResults.size());
        System.out.println("Read from CSV: " + csvResults.size());
    }
}
