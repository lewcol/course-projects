package util;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Abstract class which provides methods to connect to a database.
 */
public abstract class DatabaseConnector {
    protected static String username = "root";
    protected static String password = "password";
    protected Connection conn;

    /**
     * Gets an existing connection if it exists, otherwise creates the database connection.
     * @return Connection - a Connection to a database
     * @throws SQLException
     */
    public Connection getConnection() throws SQLException {
        if (conn == null || conn.isClosed()) createConnection();
        return conn;
    }

    /**
     * Creates a Connection to the database and stores it in the static field conn
     */
    protected abstract void createConnection() throws SQLException;
}
