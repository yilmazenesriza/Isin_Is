package com.isininis.auth;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class MemberColumns implements ApplicationRunner {
    private final JdbcTemplate jdbc;

    public MemberColumns(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void run(ApplicationArguments args) {
        Integer count = jdbc.queryForObject(
                """
                select count(*)
                from information_schema.columns
                where table_schema = 'public' and table_name = 'app_users' and column_name = 'active'
                """,
                Integer.class
        );
        if (count != null && count > 0) {
            jdbc.execute("update app_users set active = true where active is null");
            return;
        }
        jdbc.execute("alter table app_users add column active boolean not null default true");
    }
}
