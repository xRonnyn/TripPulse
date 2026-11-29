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

import java.io.IOException;
import java.util.List;

public class Main {
    public static void main(String[] args)
            throws IOException, InterruptedException {
        HttpJsonClient httpJsonClient = new HttpJsonClient();

        DataSourceRegistry registry = new DataSourceRegistry(
                List.of(
                        new OpenMeteoSource(httpJsonClient),
                        new FrankfurterSource(httpJsonClient),
                        new NasaEonetSource(httpJsonClient)
                )
        );

        DataAggregator aggregator = new DataAggregator(registry);

        CommandLineApp commandLineApp = new CommandLineApp(
                aggregator,
                registry,
                new JsonDataStorage(),
                new CsvDataStorage()
        );

        commandLineApp.run(args);
    }
}
