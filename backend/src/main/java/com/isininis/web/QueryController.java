package com.isininis.web;

import com.isininis.query.QueryService;
import com.isininis.query.QuerySettingsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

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
    public ApiResponses.QueryResponse run(@RequestBody(required = false) QueryRequest request) {
        return ApiResponses.QueryResponse.from(queries.execute(
                request == null ? null : request.sources(),
                request == null ? null : request.publishedWindow(),
                request == null ? null : request.workplaceModes()
        ));
    }

    public record QueryRequest(List<String> sources, String publishedWindow, List<String> workplaceModes) {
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
