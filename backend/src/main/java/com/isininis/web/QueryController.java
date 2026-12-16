package com.isininis.web;

import com.isininis.query.QueryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/queries")
public class QueryController {
    private final QueryService queries;

    public QueryController(QueryService queries) {
        this.queries = queries;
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
}
