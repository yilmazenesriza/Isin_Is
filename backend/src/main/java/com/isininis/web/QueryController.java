package com.isininis.web;

import com.isininis.query.QueryService;
import com.isininis.query.QuerySettingsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/queries")
public class QueryController {
    private final QueryService queries;
    private final QuerySettingsService settings;

    public QueryController(QueryService queries, QuerySettingsService settings) {
        this.queries = queries;
        this.settings = settings;
    }

    @PostMapping
    public ApiResponses.QueryResponse run() {
        return ApiResponses.QueryResponse.from(queries.execute());
    }

    @GetMapping("/latest")
    public ResponseEntity<ApiResponses.QueryResponse> latest() {
        var run = queries.latest();
        if (run == null) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(ApiResponses.QueryResponse.from(run));
    }

    @GetMapping("/limit")
    public QuerySettingsService.QueryLimit limit() {
        return settings.currentLimit();
    }
}
