
package com.trippulse.source;

import com.trippulse.model.ApiResult;

import java.util.Map;

import com.trippulse.exception.DataSourceException;

public interface DataSource {

    String name();

    Map<String, String> defaultParameters();

    ApiResult fetch(Map<String, String> parameters)
            throws DataSourceException;
}
