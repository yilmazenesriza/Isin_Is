package com.isininis.query;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class WorkplaceColumns implements ApplicationRunner {
    private final JdbcTemplate jdbc;

    public WorkplaceColumns(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void run(ApplicationArguments args) {
        Integer count = jdbc.queryForObject(
                """
                select count(*)
                from information_schema.columns
                where table_schema = 'public' and table_name = 'query_runs' and column_name = 'workplace_modes'
                """,
                Integer.class
        );
        if (count == null || count == 0) {
            jdbc.execute("alter table query_runs add column workplace_modes varchar(40) not null default ''");
        }
        jdbc.execute("update query_runs set workplace_modes = '' where workplace_modes is null");
    }
}
