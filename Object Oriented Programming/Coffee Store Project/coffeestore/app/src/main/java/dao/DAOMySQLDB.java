package dao;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Semaphore;

import domain.Customer;
import util.CustomerBuilder;
import util.CustomerBuilderImpl;
import util.CustomerDatabaseConnector;
import util.DatabaseConnector;

/**
 * Class which implements the DAO interface to provide database access using the JDBC driver and MySQL. I/O operations are handled in separate threads. 
 * This class makes use of the singleton pattern to enforce the existence of a single instance of the class.
 */
public class DAOMySQLDB implements DAO {

    /**
     * Inner class which handles loading a serialized object with a given filename in a separate thread. 
     * Has functionality to load from a file and allow the user to retrieve its contents.
     */
    private class DBLoader<T> extends Thread {
        private List<T> objectList;
        private String filename;
        DatabaseConnector dbConnector;

        protected DBLoader(String filename) {
            super();
            this.filename = filename;   
        }

        /**
         * Loads a List of Objects from the database file into the objectList field.
         * @throws IOException
         * @throws ClassNotFoundException
         * @throws ClassCastException
         */
        private void loadFromDB() throws SQLException {
            if (filename.equals("customer")) loadCustomersFromDB();
        }

        /**
         * Loads Customers from the DB row by row, building each Customer with a builder and adding them to the List.
         * @throws SQLException
         * @throws ClassCastException
         */
        @SuppressWarnings("unchecked")
        private void loadCustomersFromDB() throws SQLException, ClassCastException {
            /*
             * The builder pattern is used here, as we are looking to create an object from a large number of parameters. 
             * Instead of using a long, unwieldly constructor we can use a builder object which allows us to construct our 
             * Customer one step at a time. This pattern also allows us at a later time to create optional fields a Customer 
             * might have. Instead of defining a constructor for each possible combination of filled and unfilled optional
             * parameters, we can simply not call the method to define the fields we don't want to define.
             */
            List<Customer> custList = new ArrayList<>();
            ResultSet rSet = null;
            dbConnector = CustomerDatabaseConnector.getInstance();

            try (Connection file = dbConnector.getConnection()) {
                try (Statement stmt = file.createStatement()) {
                    String selectStmt = "select id, fName, lName, email, tel, address from customers";
                    rSet = stmt.executeQuery(selectStmt);

                    CustomerBuilder builder = CustomerBuilderImpl.getInstance();
                    while (rSet != null && rSet.next()) {
                        // DB uses 1-based indexing so the id needs to be decremented
                        builder.setId(rSet.getInt("id") - 1);
                        builder.setFName(rSet.getString("fName"));
                        builder.setLName(rSet.getString("lName"));
                        builder.setEmail(rSet.getString("email"));
                        builder.setTel(rSet.getString("tel"));
                        builder.setAddress(rSet.getString("address"));
                        custList.add(builder.getCustomer());
                    }
                }
                finally {
                    if (rSet != null) rSet.close();
                }
            }

            objectList = (List<T>) custList;
        }
            
        /**
         * Getter method for objectList.
         * @return objectList
         */
        public List<T> getObjectList() {
            return objectList;
        }

        /**
         * Executes the thread, loading the objectList from the DB if the semaphore can be acquired. Releases the semaphore when finished.
         */
        @Override
        public void run() {
            try {
                s.acquire();
                loadFromDB();
            } catch (SQLException e) {
                System.err.println("Error reading from DB: Code " + e.getErrorCode() + "State " + e.getSQLState());
                throw new RuntimeException(e.getStackTrace().toString());
            } catch (InterruptedException | ClassCastException e) {
                throw new RuntimeException(e.getStackTrace().toString());
            } 
             finally {
                s.release();
            }
        }
    }

    /**
     * Inner class which handles saving a serialized object with a given filename in a separate thread. 
     * Has functionality to save a List of Objects to a file.
     */
    private class DBSaver<T> extends Thread {
        private List<T> objectList;
        private String filename;
        DatabaseConnector dbConnector;

        protected DBSaver(List<T> objectList, String filename) {
            super();
            this.filename = filename;
            this.objectList = objectList;
        }

        /**
         * Saves the List of Objects to the DB.
         * @param objectList A List of Objects
         * @throws SQLException 
         */
        private void saveToDB() throws SQLException{
            if (filename.equals("customer")) saveCustomersToDB();
        }
            
        /**
         * Saves the list of Customers to the Database. Uses a PreparedStatement to execute the queries more efficiently.
         * @throws SQLException
         * @throws ClassCastException
         */
        private void saveCustomersToDB() throws SQLException, ClassCastException {
            @SuppressWarnings("unchecked")
            List<Customer> custList = (List<Customer>) objectList;
            dbConnector = CustomerDatabaseConnector.getInstance();
            String sql = "REPLACE INTO customers "+
            "(id, fName, lName, email, tel, address) VALUES (?, ?, ?, ?, ?, ? )";

            try (Connection file = dbConnector.getConnection()) {
                try (PreparedStatement stmt = file.prepareStatement(sql)) {
                    int rowsInserted = 0;
                    for (Customer c : custList) {
                        // DB uses 1-based indexing so the id needs to be incremented
                        stmt.setInt(1, c.getId() + 1);
                        stmt.setString(2, c.getFName());
                        stmt.setString(3, c.getLName());
                        stmt.setString(4, c.getEmail());
                        stmt.setString(5, c.getTel());
                        stmt.setString(6, c.getAddress());
                        rowsInserted += stmt.executeUpdate();
                    }
                    if (rowsInserted > 0) System.out.println("Updated " + rowsInserted + " rows.");
                }
            }
        }
            
        /**
         * Executes the thread, saving the objectList to the DB if the semaphore can be acquired. Releases the semaphore when finished.
         */
        @Override
        public void run() {
            try {
                s.acquire();
                saveToDB();
            } catch (SQLException e) {
                System.err.println("Error reading from DB: Code " + e.getErrorCode() + "State " + e.getSQLState());
                throw new RuntimeException(e.getStackTrace().toString());
            } catch (InterruptedException| ClassCastException e) {
                throw new RuntimeException(e.getStackTrace().toString());
            }
             finally {
                s.release();
            }
        }
    }

    private Semaphore s;
    private Thread.UncaughtExceptionHandler exHandler;
    private static DAOMySQLDB dao = new DAOMySQLDB();

    /**
     * Private constructor for the DAOMySQLDB class. Creates a Semaphore which permits 1 thread to access I/O. Creates an UncaughtExceptionHandler for exceptions in Threads. 
     * Stores username and password in the config.
     */
    private DAOMySQLDB() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("DB Driver not found.");
            e.printStackTrace();
            System.exit(1);
        }

        s = new Semaphore(1);
        exHandler = new Thread.UncaughtExceptionHandler() {
            @Override
            public void uncaughtException(Thread t, Throwable ex) {
                ex.printStackTrace();
            }
        };
    }

    /**
     * Gets the instance of the DAO.
     * @return The instance of DAOMySQLDB
     */
    public static DAO getInstance() {
        return dao;
    }
    
    @Override
    public <T> void saveToDB(List<T> objectList, String filename) throws IOException {
        DBSaver<T> dbSaver = new DBSaver<>(objectList, filename);
        dbSaver.setUncaughtExceptionHandler(exHandler);
        dbSaver.start();
        try {
            dbSaver.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    @Override
    public <T> List<T> loadFromDB(String filename) throws IOException {
        DBLoader<T> dbLoader = new DBLoader<>(filename);
        dbLoader.setUncaughtExceptionHandler(exHandler);
        dbLoader.start();
        try {
            dbLoader.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        return dbLoader.getObjectList();
    }
}
