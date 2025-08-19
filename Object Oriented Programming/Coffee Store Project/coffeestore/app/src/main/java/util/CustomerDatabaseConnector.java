package util;

import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Utility class which handles connections to the database of customers.
 */
public class CustomerDatabaseConnector extends DatabaseConnector {
    private static String tableName = "customerdb";
    private static CustomerDatabaseConnector customerDatabaseConnector = new CustomerDatabaseConnector();

    private CustomerDatabaseConnector(){super();}

    /**
     * Gets the instance of CustomerDatabaseConnector
     * @return
     */
    public static CustomerDatabaseConnector getInstance() {
        return customerDatabaseConnector;
    }

    /** 
     * Gets the name of the table being accessed
    */
    public static String getTableName() {
        return tableName;
    }

    protected void createConnection() throws SQLException {
        try {
            conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/" + tableName + "?allowPublicKeyRetrieval=true" + 
            "&useSSL=false&serverTimezone=UTC", username, password);
        } catch (SQLException e) {
            System.err.println("SQL Error, code " + e.getErrorCode() + ".");
            e.printStackTrace();
            throw e;
        }
    }
}

