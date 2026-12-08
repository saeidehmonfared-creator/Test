package com.freschesolutions.w1_quiz.config;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import jakarta.persistence.EntityManagerFactory;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.datasource.AbstractDataSource;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;

import com.zaxxer.hikari.HikariDataSource;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class JpaConfig {

    private static final String MISSING_CREDENTIALS_MESSAGE = "Database credentials are not configured. "
            + "See readme.md for the required setup instructions before starting the application.";

    @Value("${application.hibernate.hbm2ddl.auto}")
    private String hibernateHbm2ddl;

    @Value("${application.hibernate.show-sql}")
    private String hibernateShowSql;

    @Value("${application.hibernate.format-sql}")
    private String hibernateFormatSql;

    @Value("${application.hibernate.allow-jdbc-metadata-access}")
    private String hibernateAllowJdbcMetadataAccess;

    @Value("${application.hibernate.database-product-name}")
    private String databaseProductName;

    @Value("${application.hibernate.database-major-version}")
    private String databaseMajorVersion;

    @Value("${application.hibernate.database-minor-version}")
    private String databaseMinorVersion;

    @Value("${application.datasource.default-connection.db-host}")
    private String defaultDbHost;

    @Value("${application.datasource.default-connection.driver-class-name}")
    private String defaultDriverClassName;

    @Value("${application.datasource.default-connection.extra-libs}")
    private String defaultExtraLibs;

    @Value("${application.datasource.default-connection.username:}")
    private String defaultUsername;

    @Value("${application.datasource.default-connection.password:}")
    private String defaultPassword;

    @Value("${application.library.default-list}")
    private String defaultLibrary;

    @Bean
    @Qualifier("defaultDataSource")
    public DataSource defaultDataSource() {
        if (defaultUsername == null
                || defaultUsername.isBlank()
                || defaultPassword == null
                || defaultPassword.isBlank()) {
            // Start anyway; only connections that fall back to this datasource fail.
            log.warn(MISSING_CREDENTIALS_MESSAGE);
            return new AbstractDataSource() {
                @Override
                public Connection getConnection() throws SQLException {
                    throw new SQLException(MISSING_CREDENTIALS_MESSAGE);
                }

                @Override
                public Connection getConnection(String username, String password) throws SQLException {
                    throw new SQLException(MISSING_CREDENTIALS_MESSAGE);
                }
            };
        }
        String jdbcUrl =
                "jdbc:as400://" + defaultDbHost + ";naming=system;prompt=false;date format=iso;time format=iso;"
                        + "translate binary=true;libraries=" + libraryList();
        return DataSourceBuilder.create()
                .type(HikariDataSource.class)
                .url(jdbcUrl)
                .username(defaultUsername)
                .password(defaultPassword)
                .driverClassName(defaultDriverClassName)
                .build();
    }

    /** Library list of the default connection, spaces removed as in IbmiAuthenticationProvider. */
    private String libraryList() {
        String libraries = defaultLibrary == null ? "" : defaultLibrary.replace(" ", "");
        String extraLibs = defaultExtraLibs == null ? "" : defaultExtraLibs.replace(" ", "");
        if (libraries.isEmpty()) {
            return extraLibs;
        }
        return extraLibs.isEmpty() ? libraries : libraries + "," + extraLibs;
    }

    @Bean
    @Primary
    public DataSource dataSource(@Qualifier("defaultDataSource") DataSource defaultDataSource) {
        RoutingDataSource routingDataSource = new RoutingDataSource();
        routingDataSource.setDefaultDataSource(defaultDataSource);
        return routingDataSource;
    }

    @Bean
    public LocalContainerEntityManagerFactoryBean entityManagerFactory(DataSource dataSource) {
        LocalContainerEntityManagerFactoryBean em = new LocalContainerEntityManagerFactoryBean();
        em.setDataSource(dataSource);
        em.setPackagesToScan("com.freschesolutions.w1_quiz");

        HibernateJpaVendorAdapter vendorAdapter = new HibernateJpaVendorAdapter();
        vendorAdapter.setShowSql(true);
        em.setJpaVendorAdapter(vendorAdapter);

        Map<String, Object> properties = new HashMap<>();
        properties.put("hibernate.hbm2ddl.auto", hibernateHbm2ddl);
        properties.put("hibernate.show_sql", hibernateShowSql);
        properties.put("hibernate.format_sql", hibernateFormatSql);
        properties.put("hibernate.boot.allow_jdbc_metadata_access", hibernateAllowJdbcMetadataAccess);
        // Name and both versions go together: Hibernate's DB2 resolution fails on a major version alone.
        if (!databaseProductName.isBlank()) {
            properties.put("jakarta.persistence.database-product-name", databaseProductName);
            properties.put("jakarta.persistence.database-major-version", databaseMajorVersion);
            properties.put("jakarta.persistence.database-minor-version", databaseMinorVersion);
        }

        em.setJpaPropertyMap(properties);

        return em;
    }

    @Bean
    public PlatformTransactionManager transactionManager(EntityManagerFactory emf) {
        return new JpaTransactionManager(emf);
    }
}
