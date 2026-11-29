
package com.trippulse;

import com.trippulse.client.HttpJsonClient;
import com.trippulse.registry.DataSourceRegistry;
import com.trippulse.source.DataSource;
import com.trippulse.source.FrankfurterSource;
import com.trippulse.source.NasaEonetSource;
import com.trippulse.source.OpenMeteoSource;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        HttpJsonClient httpJsonClient = new HttpJsonClient();

        DataSourceRegistry registry = new DataSourceRegistry(
                List.of(
                        new OpenMeteoSource(httpJsonClient),
                        new FrankfurterSource(httpJsonClient),
                        new NasaEonetSource(httpJsonClient)
                )
        );

        System.out.println("Registered sources:");

        for (DataSource source : registry.getAll()) {
            System.out.println("- " + source.name());
        }

        System.out.println();

        registry.find("NASA EONET").ifPresentOrElse(
                source -> System.out.println(
                        "Found source: " + source.name()
                ),
                () -> System.out.println("Source not found")
        );
    }
}
