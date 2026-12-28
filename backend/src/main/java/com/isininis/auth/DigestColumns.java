package com.isininis.auth;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class DigestColumns implements ApplicationRunner {
    private final JdbcTemplate jdbc;

    public DigestColumns(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void run(ApplicationArguments args) {
        addColumn("digest_hour", "alter table app_users add column digest_hour integer not null default 8");
        addColumn("digest_minute", "alter table app_users add column digest_minute integer not null default 15");
        addColumn("last_digest_at", "alter table app_users add column last_digest_at timestamptz");
        addColumn("digest_enabled", "alter table app_users add column digest_enabled boolean not null default false");
        addColumn("digest_settings_changed_at", "alter table app_users add column digest_settings_changed_at timestamptz");
        addColumn("digest_published_window", "alter table app_users add column digest_published_window varchar(8) not null default ''");
        addColumn("digest_workplace_modes", "alter table app_users add column digest_workplace_modes varchar(40) not null default ''");
        addColumn("digest_sources", "alter table app_users add column digest_sources varchar(240) not null default ''");
        jdbc.execute("update app_users set digest_hour = 8 where digest_hour is null");
        jdbc.execute("update app_users set digest_minute = 15 where digest_minute is null");
        jdbc.execute("update app_users set digest_published_window = '' where digest_published_window is null");
        jdbc.execute("update app_users set digest_workplace_modes = '' where digest_workplace_modes is null");
        jdbc.execute("update app_users set digest_sources = '' where digest_sources is null");
    }

    private void addColumn(String name, String sql) {
        Integer count = jdbc.queryForObject(
                """
                select count(*)
                from information_schema.columns
                where table_schema = 'public' and table_name = 'app_users' and column_name = ?
                """,
                Integer.class,
                name
        );
        if (count == null || count == 0) {
            jdbc.execute(sql);
        }
    }
}
