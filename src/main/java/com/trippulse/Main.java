
package com.trippulse;

import com.trippulse.aggregator.DataAggregator;
import com.trippulse.cli.CommandLineApp;
import com.trippulse.client.HttpJsonClient;
import com.trippulse.registry.DataSourceRegistry;
import com.trippulse.source.FrankfurterSource;
import com.trippulse.source.NasaEonetSource;
import com.trippulse.source.OpenMeteoSource;
import com.trippulse.storage.CsvDataStorage;
import com.trippulse.storage.JsonDataStorage;
import com.trippulse.exception.TripPulseException;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Main {

    public static void main(String[] args) {
        ExecutorService executorService = Executors.newFixedThreadPool(3);

        try {
            HttpJsonClient httpJsonClient = new HttpJsonClient();

            DataSourceRegistry registry = new DataSourceRegistry(
                    List.of(
                            new OpenMeteoSource(httpJsonClient),
                            new FrankfurterSource(httpJsonClient),
                            new NasaEonetSource(httpJsonClient)
                    )
            );

            DataAggregator aggregator = new DataAggregator(executorService);

            CommandLineApp commandLineApp = new CommandLineApp(
                    aggregator,
                    registry,
                    new JsonDataStorage(),
                    new CsvDataStorage()
            );

            commandLineApp.run(args);

        } catch (TripPulseException e) {
            System.err.println("TripPulse error: " + e.getMessage());

        } finally {
            executorService.shutdown();
        }
    }
}
