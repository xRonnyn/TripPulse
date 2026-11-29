
package com.trippulse;

import com.trippulse.aggregator.DataAggregator;
import com.trippulse.client.HttpJsonClient;
import com.trippulse.model.ApiResult;
import com.trippulse.registry.DataSourceRegistry;
import com.trippulse.source.FrankfurterSource;
import com.trippulse.source.NasaEonetSource;
import com.trippulse.source.OpenMeteoSource;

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

        System.out.println("Collected results: " + results.size());

        for (ApiResult result : results) {
            System.out.println("\nSource: " + result.getSource());
            System.out.println("Fetched at: " + result.getFetchedAt());
            System.out.println("Parameters: " + result.getParameters());
            System.out.println("Data: " + result.getData());
        }
    }
}
