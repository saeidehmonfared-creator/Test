package com.freschesolutions.w1_quiz.config;

import java.sql.Connection;
import java.sql.SQLException;

import javax.sql.DataSource;

import org.springframework.jdbc.datasource.AbstractDataSource;

import com.freschesolutions.w1_quiz.tool.UserRequestContext;

import lombok.RequiredArgsConstructor;
import lombok.Setter;

@RequiredArgsConstructor
public class RoutingDataSource extends AbstractDataSource {

    @Setter
    private DataSource defaultDataSource;

    @Override
    public Connection getConnection() throws SQLException {
        DataSource datasource = getDataSource();
        return datasource.getConnection();
    }

    private DataSource getDataSource() throws SQLException {
        // If no request context is available (e.g., during application startup),
        // use the default datasource
        if (!UserRequestContext.isRequestContextAvailable()
                || UserRequestContext.getUsername().isEmpty()) {
            if (defaultDataSource != null) {
                return defaultDataSource;
            }
            throw new SQLException("No request context available and no default datasource configured");
        }

        // Get the datasource for the current username and library
        DataSource datasource = UserRequestContext.getDatasource(UserRequestContext.getUsername());
        if (datasource == null) {
            // If no datasource found for the current user, fall back to the default
            if (defaultDataSource != null) {
                return defaultDataSource;
            }
            throw new SQLException("Datasource not found for user: " + UserRequestContext.getUsername());
        }
        return datasource;
    }

    @Override
    public Connection getConnection(String username, String password) throws SQLException {
        return getDataSource().getConnection();
    }
}
