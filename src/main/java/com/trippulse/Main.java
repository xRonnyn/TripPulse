package com.trippulse;

import com.trippulse.client.HttpJsonClient;
import com.trippulse.model.ApiResult;
import com.trippulse.source.FrankfurterSource;

import java.util.Map;

public class Main {

    public static void main(String[] args) throws Exception {
        HttpJsonClient httpJsonClient = new HttpJsonClient();

        FrankfurterSource source =
                new FrankfurterSource(httpJsonClient);

        Map<String, String> parameters = Map.of(
                "base", "EUR",
                "quotes", "USD,GBP"
        );

        ApiResult result = source.fetch(parameters);

        System.out.println("Источник: " + result.getSource());
        System.out.println("Время получения: " + result.getFetchedAt());
        System.out.println("Полученные данные:");
        System.out.println(result.getData());
    }
}