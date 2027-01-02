package com.swifthaul.trip;

import liquibase.Liquibase;
import liquibase.Contexts;
import liquibase.LabelExpression;
import liquibase.database.jvm.JdbcConnection;
import liquibase.resource.ClassLoaderResourceAccessor;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import javax.sql.DataSource;

@SpringBootTest(classes = TripServiceApplicationTests.class)
@ActiveProfiles("liquibase")
class LiquibaseRollbackTest {

    @Autowired
    private DataSource dataSource;

    @Test
    void rollbackLastChangeset() throws Exception {

        try (Liquibase liquibase = new Liquibase(
                "db/changelog/db.changelog-master.yaml",
                new ClassLoaderResourceAccessor(),
                new JdbcConnection(dataSource.getConnection())
        )) {

            liquibase.rollback(
                    1,
                    new Contexts(),
                    new LabelExpression()
            );
        }
    }
}
