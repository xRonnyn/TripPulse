package com.trippulse.storage;

import com.trippulse.model.ApiResult;

import java.nio.file.Path;
import java.util.List;

import com.trippulse.exception.StorageException;

public interface DataStorage {
    void save(List<ApiResult> results, Path file, boolean append)
            throws StorageException;

    List<ApiResult> read(Path file) throws StorageException;
}
