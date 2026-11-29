
package com.trippulse.source;

import com.trippulse.model.ApiResult;

import java.io.IOException;
import java.util.Map;

public interface DataSource {

    String name();

    Map<String, String> defaultParameters();

    ApiResult fetch(Map<String, String> parameters)
            throws IOException, InterruptedException;
}
