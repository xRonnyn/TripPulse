package com.trippulse.config;

import com.trippulse.client.HttpJsonClient;
import com.trippulse.registry.DataSourceRegistry;
import com.trippulse.source.FrankfurterSource;
import com.trippulse.source.NasaEonetSource;
import com.trippulse.source.OpenMeteoSource;
import com.trippulse.aggregator.DataAggregator;
import com.trippulse.storage.CsvDataStorage;
import com.trippulse.storage.JsonDataStorage;
import com.trippulse.cli.CommandLineApp;
import java.util.concurrent.ExecutorService;
import com.trippulse.exception.DuplicateDataSourceException;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class AppConfig {

    @Bean
    public HttpJsonClient httpJsonClient() {
        return new HttpJsonClient();
    }

    @Bean
    public OpenMeteoSource openMeteoSource(HttpJsonClient httpJsonClient) {
        return new OpenMeteoSource(httpJsonClient);
    }

    @Bean
    public FrankfurterSource frankfurterSource(HttpJsonClient httpJsonClient) {
        return new FrankfurterSource(httpJsonClient);
    }

    @Bean
    public NasaEonetSource nasaEonetSource(HttpJsonClient httpJsonClient) {
        return new NasaEonetSource(httpJsonClient);
    }

    @Bean
    public DataSourceRegistry dataSourceRegistry(
            OpenMeteoSource openMeteoSource,
            FrankfurterSource frankfurterSource,
            NasaEonetSource nasaEonetSource
    ) throws DuplicateDataSourceException {
        return new DataSourceRegistry(
                List.of(
                        openMeteoSource,
                        frankfurterSource,
                        nasaEonetSource
                )
        );
    }
    @Bean
    public DataAggregator dataAggregator(ExecutorService dataSourceExecutor) {
        return new DataAggregator(dataSourceExecutor);
    }

    @Bean
    public JsonDataStorage jsonDataStorage() {
        return new JsonDataStorage();
    }

    @Bean
    public CsvDataStorage csvDataStorage() {
        return new CsvDataStorage();
    }

    @Bean
    public CommandLineApp commandLineApp(
            DataAggregator aggregator,
            DataSourceRegistry registry,
            JsonDataStorage jsonDataStorage,
            CsvDataStorage csvDataStorage
    ) {
        return new CommandLineApp(
                aggregator,
                registry,
                jsonDataStorage,
                csvDataStorage
        );
    }
}
