package com.trippulse;

import com.trippulse.client.HttpJsonClient;
import com.trippulse.model.ApiResult;
import com.trippulse.source.OpenMeteoSource;

import java.util.Map;

public class Main {

    public static void main(String[] args) throws Exception {
        HttpJsonClient httpJsonClient = new HttpJsonClient();

        OpenMeteoSource source =
                new OpenMeteoSource(httpJsonClient);

        Map<String, String> parameters = Map.of(
                "latitude", "59.94",
                "longitude", "30.31"
        );

        ApiResult result = source.fetch(parameters);

        System.out.println("Источник: " + result.getSource());
        System.out.println("Время получения: " + result.getFetchedAt());
        System.out.println("Полученные данные:");
        System.out.println(result.getData());
    }
}