
package com.trippulse.storage;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.trippulse.exception.StorageException;
import com.trippulse.model.ApiResult;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CsvDataStorage implements DataStorage {

    private static final String HEADER =
            "source,parameters,fetchedAt,data";

    private final ObjectMapper objectMapper;

    public CsvDataStorage() {
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public void save(List<ApiResult> results, Path file, boolean append)
            throws StorageException {

        try {
            Path parent = file.toAbsolutePath().getParent();

            if (parent != null) {
                Files.createDirectories(parent);
            }

            boolean writeHeader = !append
                    || !Files.exists(file)
                    || Files.size(file) == 0;

            StandardOpenOption[] options = append
                    ? new StandardOpenOption[]{
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            }
                    : new StandardOpenOption[]{
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING
            };

            try (BufferedWriter writer =
                         Files.newBufferedWriter(file, options)) {

                if (writeHeader) {
                    writer.write(HEADER);
                    writer.newLine();
                }

                for (ApiResult result : results) {
                    writer.write(toCsvLine(result));
                    writer.newLine();
                }
            }

        } catch (IOException e) {
            throw new StorageException(
                    "Failed to save CSV data to file: " + file,
                    e
            );
        }
    }

    @Override
    public List<ApiResult> read(Path file) throws StorageException {

        try {
            List<ApiResult> results = new ArrayList<>();

            try (BufferedReader reader = Files.newBufferedReader(file)) {
                String header = reader.readLine();

                if (header == null) {
                    return results;
                }

                if (!HEADER.equals(header)) {
                    throw new IOException("Invalid CSV header");
                }

                String line;

                while ((line = reader.readLine()) != null) {
                    if (!line.isBlank()) {
                        results.add(fromCsvLine(line));
                    }
                }
            }

            return results;

        } catch (IOException e) {
            throw new StorageException(
                    "Failed to read CSV data from file: " + file,
                    e
            );
        }
    }

    private String toCsvLine(ApiResult result) throws IOException {
        return escape(result.getSource()) + ","
                + escape(objectMapper.writeValueAsString(
                result.getParameters())) + ","
                + escape(result.getFetchedAt().toString()) + ","
                + escape(objectMapper.writeValueAsString(
                result.getData()));
    }

    private ApiResult fromCsvLine(String line) throws IOException {
        List<String> fields = parseCsvLine(line);

        if (fields.size() != 4) {
            throw new IOException("Invalid CSV row: " + line);
        }

        Map<String, String> parameters =
                objectMapper.readValue(
                        fields.get(1),
                        new TypeReference<>() {}
                );

        Instant fetchedAt = Instant.parse(fields.get(2));

        Map<String, Object> data =
                objectMapper.readValue(
                        fields.get(3),
                        new TypeReference<>() {}
                );

        return new ApiResult(
                fields.get(0),
                parameters,
                fetchedAt,
                data
        );
    }

    private String escape(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    private List<String> parseCsvLine(String line) throws IOException {
        List<String> fields = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean insideQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char current = line.charAt(i);

            if (current == '"') {
                if (insideQuotes
                        && i + 1 < line.length()
                        && line.charAt(i + 1) == '"') {
                    field.append('"');
                    i++;
                } else {
                    insideQuotes = !insideQuotes;
                }
            } else if (current == ',' && !insideQuotes) {
                fields.add(field.toString());
                field.setLength(0);
            } else {
                field.append(current);
            }
        }

        if (insideQuotes) {
            throw new IOException("Unclosed CSV quote");
        }

        fields.add(field.toString());
        return fields;
    }
}
