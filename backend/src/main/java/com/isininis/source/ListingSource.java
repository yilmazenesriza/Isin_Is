package com.isininis.source;

import com.isininis.domain.Enums;
import com.isininis.domain.Profile;

public interface ListingSource {
    Enums.JobSource kind();

    boolean enabledFor(Enums.Target target);

    SourceBatch fetch(Profile profile);

    /** Hourly catalog crawl without a personal search query. */
    default boolean catalogCapable() {
        return enabledFor(Enums.Target.KAMU);
    }
}
