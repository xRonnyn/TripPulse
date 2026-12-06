
package com.trippulse.registry;

import com.trippulse.source.DataSource;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.trippulse.exception.DuplicateDataSourceException;

public class DataSourceRegistry {
    private final Map<String, DataSource> sources;

    public DataSourceRegistry(List<DataSource> dataSources) throws DuplicateDataSourceException{
        Map<String, DataSource> registeredSources = new LinkedHashMap<>();

        for (DataSource source : dataSources) {
            String name = source.name();

            if (registeredSources.containsKey(name)) {
                throw new DuplicateDataSourceException(
                        "Duplicate data source: " + name
                );
            }

            registeredSources.put(name, source);
        }

        this.sources = Collections.unmodifiableMap(registeredSources);
    }

    public Optional<DataSource> find(String name) {
        return Optional.ofNullable(sources.get(name));
    }

    public List<DataSource> getAll() {
        return List.copyOf(sources.values());
    }
}
