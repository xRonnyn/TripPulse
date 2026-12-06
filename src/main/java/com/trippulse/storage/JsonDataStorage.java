
package com.trippulse.storage;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.trippulse.exception.StorageException;
import com.trippulse.model.ApiResult;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class JsonDataStorage implements DataStorage {

    private final ObjectMapper objectMapper;

    public JsonDataStorage() {
        this.objectMapper = new ObjectMapper()
                .enable(SerializationFeature.INDENT_OUTPUT);
    }

    @Override
    public void save(List<ApiResult> results, Path file, boolean append)
            throws StorageException {

        try {
            List<Map<String, Object>> records = new ArrayList<>();

            if (append && Files.exists(file) && Files.size(file) > 0) {
                records.addAll(readRecords(file));
            }

            for (ApiResult result : results) {
                records.add(toMap(result));
            }

            Path parent = file.toAbsolutePath().getParent();

            if (parent != null) {
                Files.createDirectories(parent);
            }

            objectMapper.writeValue(file.toFile(), records);

        } catch (IOException e) {
            throw new StorageException(
                    "Failed to save JSON data to file: " + file,
                    e
            );
        }
    }

    @Override
    public List<ApiResult> read(Path file) throws StorageException {

        try {
            List<Map<String, Object>> records = readRecords(file);
            List<ApiResult> results = new ArrayList<>();

            for (Map<String, Object> record : records) {
                results.add(fromMap(record));
            }

            return results;

        } catch (IOException e) {
            throw new StorageException(
                    "Failed to read JSON data from file: " + file,
                    e
            );
        }
    }

    private List<Map<String, Object>> readRecords(Path file)
            throws IOException {

        return objectMapper.readValue(
                file.toFile(),
                new TypeReference<>() {}
        );
    }

    private Map<String, Object> toMap(ApiResult result) {
        Map<String, Object> record = new LinkedHashMap<>();

        record.put("source", result.getSource());
        record.put("parameters", result.getParameters());
        record.put("fetchedAt", result.getFetchedAt().toString());
        record.put("data", result.getData());

        return record;
    }

    private ApiResult fromMap(Map<String, Object> record) {
        String source = (String) record.get("source");

        Map<String, String> parameters =
                objectMapper.convertValue(
                        record.get("parameters"),
                        new TypeReference<>() {}
                );

        Instant fetchedAt = Instant.parse(
                (String) record.get("fetchedAt")
        );

        Map<String, Object> data =
                objectMapper.convertValue(
                        record.get("data"),
                        new TypeReference<>() {}
                );

        return new ApiResult(source, parameters, fetchedAt, data);
    }
}
