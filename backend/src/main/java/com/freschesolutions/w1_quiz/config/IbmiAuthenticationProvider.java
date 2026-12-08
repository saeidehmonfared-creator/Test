package com.freschesolutions.w1_quiz.config;

import java.util.ArrayList;
import java.util.Objects;

import javax.sql.DataSource;

import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Component;

import com.freschesolutions.w1_quiz.tool.UserRequestContext;
import com.ibm.as400.access.AS400;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@RequiredArgsConstructor
public class IbmiAuthenticationProvider implements AuthenticationProvider {

    @Value("${application.datasource.default-connection.db-host}")
    private String host;

    @Value("${application.datasource.default-connection.driver-class-name}")
    private String driverClassName;

    @Value("${application.datasource.default-connection.extra-libs}")
    private String extraLibs;

    @Value("${application.library.default-list}")
    private String defaultLibraryList;

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        String username = authentication.getName();
        UserRequestContext.setUsername(username);
        String password = authentication.getCredentials().toString();

        final long startTime = System.currentTimeMillis();

        AS400 ibmI = null;
        try {
            ibmI = new AS400(host, username, password.toCharArray());
            if (ibmI.validateSignon()) {
                if (Objects.isNull(UserRequestContext.getDatasource(username))) {
                    UserRequestContext.setDatasource(username, createDataSource(username, password));
                }
                return new UsernamePasswordAuthenticationToken(username, password, new ArrayList<>());
            }
        } catch (Exception e) {
            log.error("Error while validating IBM i user profile <{}> ", username, e);
            throw new BadCredentialsException("IBM i authentication failed", e);
        } finally {
            if (Objects.nonNull(ibmI)) {
                ibmI.disconnectAllServices();
                log.debug(
                        "IBM i user profile <{}> validation processed in {} ms.",
                        username,
                        System.currentTimeMillis() - startTime);
            }
        }
        throw new BadCredentialsException("Invalid credentials");
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return authentication.equals(UsernamePasswordAuthenticationToken.class);
    }

    private DataSource createDataSource(String username, String password) {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(buildJdbcUrl());
        config.setUsername(username);
        config.setPassword(password);
        config.setDriverClassName(driverClassName);
        HikariDataSource hikariDataSource = new HikariDataSource(config);
        return hikariDataSource;
    }

    private String buildJdbcUrl() {
        StringBuilder libraries = new StringBuilder();
        if (extraLibs != null && !extraLibs.isEmpty()) {
            if (libraries.length() > 0) {
                libraries.append(",");
            }
            libraries.append(extraLibs);
        }
        if (defaultLibraryList != null && !defaultLibraryList.isEmpty()) {
            if (libraries.length() > 0) {
                libraries.append(",");
            }
            libraries.append(defaultLibraryList.replace(" ", ""));
        }
        if (StringUtils.isNotBlank(UserRequestContext.getLibrary())) {
            if (libraries.length() > 0) {
                libraries.append(",");
            }
            libraries.append(UserRequestContext.getLibrary());
        }

        String baseUrl = String.format(
                "jdbc:as400://%s;naming=system;prompt=false;date format=iso;time format=iso;translate binary=true;transaction isolation=none",
                host);
        if (libraries.length() > 0) {
            baseUrl += ";libraries=" + libraries;
        }
        log.debug("Built jdbc URL : {}", baseUrl);
        return baseUrl;
    }
}
