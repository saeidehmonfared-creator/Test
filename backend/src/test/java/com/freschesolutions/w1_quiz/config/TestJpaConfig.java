package com.freschesolutions.w1_quiz.config;

import javax.sql.DataSource;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType;

/**
 * Test configuration that replaces the production IBM i AS400 datasource with an
 * in-memory H2 database for {@code @DataJpaTest} integration tests.
 *
 * <p>Uses H2 in DB2 compatibility mode ({@code MODE=DB2}) to approximate IBM i DB2 SQL
 * syntax. The {@code @Primary} annotation ensures this bean takes precedence over the
 * production {@code JpaConfig.dataSource()} bean, bypassing the AS400 driver and
 * {@code RoutingDataSource} entirely in the test slice.
 *
 * <p>Usage in repository tests:
 * <pre>
 * {@code
 * @DataJpaTest
 * @Import(TestJpaConfig.class)
 * @AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
 * class MyRepositoryTest { ... }
 * }
 * </pre>
 *
 * <p>Known limitations:
 * <ul>
 *   <li>IBM i-specific native SQL (library-qualified names, {@code FOR FETCH ONLY},
 *       system catalog functions) is not supported by H2. Tests for such methods
 *       must be annotated with {@code @Disabled}.</li>
 *   <li>H2 {@code MODE=DB2} covers most common DB2 SQL but not all edge cases.</li>
 * </ul>
 */
@TestConfiguration
public class TestJpaConfig {
    /**
     * Provides an H2 in-memory datasource in DB2 compatibility mode.
     *
     * <p>Configuration options:
     * <ul>
     *   <li>{@code MODE=DB2} — enables DB2 SQL compatibility</li>
     *   <li>{@code DB_CLOSE_DELAY=-1} — keeps the database alive for the full test session</li>
     *   <li>{@code NON_KEYWORDS=VALUE} — prevents H2 treating VALUE as a reserved keyword,
     *       which is common in IBM i column names</li>
     * </ul>
     *
     * @return H2 embedded datasource configured for DB2 compatibility
     */
    @Bean
    @Primary
    public DataSource testDataSource() {
        return new EmbeddedDatabaseBuilder()
                .setType(EmbeddedDatabaseType.H2)
                .setName("testdb;MODE=DB2;DB_CLOSE_DELAY=-1;NON_KEYWORDS=VALUE")
                .build();
    }
}
