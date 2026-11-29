package com.trippulse.storage;

import com.trippulse.model.ApiResult;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public interface DataStorage {
    void save(List<ApiResult> results, Path file, boolean append)
            throws IOException;

    List<ApiResult> read(Path file) throws IOException;
}
