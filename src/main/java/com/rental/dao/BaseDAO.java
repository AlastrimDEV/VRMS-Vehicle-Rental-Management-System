// BaseDAO.java
package com.rental.dao;

import com.rental.database.DatabaseConnection;
import com.rental.exception.DatabaseException;

import java.sql.Connection;

public abstract class BaseDAO {
    protected Connection connection;

    protected BaseDAO() {
        try {
            this.connection = DatabaseConnection.getInstance().getConnection();
        } catch (DatabaseException e) {
            throw new RuntimeException("Failed to initialize DAO: " + e.getMessage(), e);
        }
    }

    protected Connection getConnection() throws DatabaseException {
        if (connection == null || !isConnectionValid()) {
            connection = DatabaseConnection.getInstance().getConnection();
        }
        return connection;
    }

    private boolean isConnectionValid() {
        try {
            return connection != null && !connection.isClosed();
        } catch (Exception e) {
            return false;
        }
    }
}
