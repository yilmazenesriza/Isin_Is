package com.isininis.profile;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.Set;

@Component
public class ScoreColumns implements ApplicationRunner {
    private static final Set<String> SCORE_COLUMNS = Set.of(
            "kpssp1", "kpssp2", "kpssp3",
            "kpss_p1", "kpss_p2", "kpss_p3",
            "kpss_onlisans", "kpss_ortaogretim",
            "yds_score", "ales_score"
    );

    private final JdbcTemplate jdbc;

    public ScoreColumns(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void run(ApplicationArguments args) {
        jdbc.query(
                """
                select column_name, data_type
                from information_schema.columns
                where table_schema = 'public' and table_name = 'profiles'
                """,
                (rs, rowNum) -> new Column(rs.getString("column_name"), rs.getString("data_type"))
        ).forEach(column -> {
            String name = column.name().toLowerCase(Locale.ROOT);
            if (!SCORE_COLUMNS.contains(name) || !name.matches("[a-z0-9_]+")) {
                return;
            }
            if (!"integer".equals(column.type()) && !"bigint".equals(column.type()) && !"smallint".equals(column.type())) {
                return;
            }
            jdbc.execute("alter table profiles alter column " + name
                    + " type double precision using " + name + "::double precision");
        });
    }

    private record Column(String name, String type) {
    }
}
