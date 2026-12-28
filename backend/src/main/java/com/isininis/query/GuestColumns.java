package com.isininis.query;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class GuestColumns implements ApplicationRunner {
    private final JdbcTemplate jdbc;

    public GuestColumns(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void run(ApplicationArguments args) {
        Integer count = jdbc.queryForObject(
                """
                select count(*)
                from information_schema.columns
                where table_schema = 'public' and table_name = 'profiles' and column_name = 'guest_token'
                """,
                Integer.class
        );
        if (count == null || count == 0) {
            jdbc.execute("alter table profiles add column guest_token varchar(64)");
            jdbc.execute("create unique index if not exists profiles_guest_token_key on profiles (guest_token)");
        }
    }
}
