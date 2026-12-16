package com.isininis.source;

import java.util.List;

public record SourceBatch(List<FetchedJob> jobs, int fetched, String message, boolean ok) {
    public static SourceBatch failed(String message) {
        return new SourceBatch(List.of(), 0, message, false);
    }

    public static SourceBatch empty(String message) {
        return new SourceBatch(List.of(), 0, message, true);
    }
}
