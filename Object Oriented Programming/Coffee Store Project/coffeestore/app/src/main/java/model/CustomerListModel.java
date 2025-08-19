package model;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import dao.DAO;
import dao.DAOMySQLDB;
import dao.DAOSerialize;
import domain.Customer;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * A class representing the Model of the Customer List, following the MVC Architecture.
 * @author Leon Collins Lewsley
 */

public class CustomerListModel {
    private ObservableList<Customer> observableCustomerList;
    private DAO db;
    private Integer lastId;

    public CustomerListModel() {
        db = DAOMySQLDB.getInstance();
        observableCustomerList = FXCollections.<Customer>observableArrayList();
    }
   
    /**
     * Overwrite the observableCustomerList with an empty ObservableList.
     */
    private void reinitialiseObservable() {
        observableCustomerList = FXCollections.<Customer>observableArrayList();
    }
    
    /** 
     * Converts a List of Customers into an ObservableList of customers and assigns it to the observableCustomerList.
     * @param custList The List of Customers to be converted
     */
    private void convertToObservableFromList(List<Customer> custList) {
        reinitialiseObservable();
        for (Customer c : custList) observableCustomerList.add(c);
    }

    /**
     * Creates a List of Customers from the Customers of an ObservableList.
     * @return A List of Customers
     */
    private List<Customer> convertFromObservableToList() {
        return new ArrayList<>(observableCustomerList);
    }

    /**
     * Getter method for the observableCustomerList.
     * @return observableCustomerList
     */
    public ObservableList<Customer> getObservableCustomerList() {
        return this.observableCustomerList;
    }

    /**
     * Removes a Customer from the observableCustomerList.
     * @param index The index of the Customer to be removed in the list
     */
    public void removeCustomerFromList(int index) {
        if (index > -1) this.observableCustomerList.remove(index);
        else System.err.println("Index Out of Bounds: No Customer was selected.");
    }

    /**
     * Adds a Customer to the observableCustomerList.
     * @param c The Customer to be added to the list
     */
    public void addCustomerToList(Customer c) {
        this.observableCustomerList.add(c);
    }

    /**
     * Adds a Customer to the observableCustomerList.
     * @param fName The first name of the Customer to be added to the list
     * @param lName The last name of the Customer to be added to the list
     * @param email The email of the Customer to be added to the list
     * @param tel The telephone number of the Customer to be added to the list
     * @param address The address of the Customer to be added to the list
     */
    public void addCustomerToList(String fName, String lName, String email, String tel, String address) {
        this.observableCustomerList.add(new Customer(++lastId, fName, lName, email, tel, address));
    }

    /**
     * Call the method to save the List of Customers to the database.
     * @throws IOException
     */
    public void saveCustomersToDB() throws IOException {
        db.saveToDB(convertFromObservableToList(), "customer");
    }

    /**
     * Call the method to load the List of Customers from the database.
     * @throws IOException
     */
    public void loadCustomersFromDB() throws IOException {
        List <Customer> dbList = db.loadFromDB("customer");
        // If the list is empty, the first Product should have id 0
        if (dbList.isEmpty()) lastId = -1;
        // Otherwise should increment by 1 from the last Product's id
        else lastId = dbList.getLast().getId();
        convertToObservableFromList(dbList);
    }
}
