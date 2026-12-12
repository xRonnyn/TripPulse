
package com.trippulse.controller;

import com.trippulse.registry.DataSourceRegistry;
import com.trippulse.source.DataSource;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/sources")
public class SourceController {

    private final DataSourceRegistry registry;

    public SourceController(DataSourceRegistry registry) {
        this.registry = registry;
    }

    @GetMapping
    public List<String> getSources() {
        return registry.getAll()
                .stream()
                .map(DataSource::name)
                .toList();
    }
}
