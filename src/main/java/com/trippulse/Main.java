
package com.trippulse;

import com.trippulse.client.HttpJsonClient;
import com.trippulse.model.ApiResult;
import com.trippulse.source.NasaEonetSource;

import java.util.Map;

public class Main {
    public static void main(String[] args)
            throws Exception {

        HttpJsonClient httpJsonClient = new HttpJsonClient();

        NasaEonetSource source =
                new NasaEonetSource(httpJsonClient);

        Map<String, String> parameters = Map.of(
                "status", "open",
                "limit", "5",
                "days", "30",
                "category", "wildfires"
        );

        ApiResult result = source.fetch(parameters);

        System.out.println("Source: " + result.getSource());
        System.out.println("Parameters: " + result.getParameters());
        System.out.println("Fetched at: " + result.getFetchedAt());
        System.out.println("Data: " + result.getData());
    }
}
