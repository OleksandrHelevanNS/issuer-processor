package com.nerdysoft.issuer.authorization;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@Testcontainers
@SpringBootTest
class ApplicationStartupIT {
    @Container
    @ServiceConnection
    static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:18.7-alpine");

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void liquibaseAppliesAllChangeSets() {
        List<String> applied = jdbc.queryForList(
                "select id from public.auth_databasechangelog order by orderexecuted", String.class);

        assertThat(applied).containsExactly("0000-create-schema", "0001-create-card-authorization",
                "0002-add-merchant-and-channel");
    }

    @Test
    void ownTablesExist() {
        List<String> tables = jdbc.queryForList(
                "select table_name from information_schema.tables where table_schema = 'auth'", String.class);

        assertThat(tables).contains("card_authorization");
    }

    @Test
    void noColumnCanHoldClearPan() {
        List<String> columns = jdbc.queryForList(
                "select column_name from information_schema.columns where table_schema = 'auth'", String.class);

        assertThat(columns).doesNotContain("pan", "card_number", "track2");
    }
}
