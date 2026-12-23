package com.isininis.auth;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class RateLimitSchema {
    public RateLimitSchema(JdbcTemplate jdbc) {
        jdbc.execute("""
                create table if not exists rate_limit_windows (
                  limit_key varchar(280) primary key,
                  hit_count integer not null,
                  reset_at timestamptz not null
                )
                """);
        jdbc.execute("""
                create table if not exists bot_challenges (
                  id varchar(64) primary key,
                  answer_hash varchar(64) not null,
                  issued_at timestamptz not null,
                  expires_at timestamptz not null
                )
                """);
    }
}
