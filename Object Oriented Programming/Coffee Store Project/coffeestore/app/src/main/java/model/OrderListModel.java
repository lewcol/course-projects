package model;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import dao.DAO;
import dao.DAOSerialize;
import domain.Order;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * A class representing the Model of the Order List, following the MVC Architecture.
 * @author Leon Collins Lewsley
 */

public class OrderListModel {
    private ObservableList<Order> observableOrderList;
    private DAO db;
    private Integer lastId;

    public OrderListModel() {
        db = DAOSerialize.getInstance();
        observableOrderList = FXCollections.<Order>observableArrayList();
    }
   
    /**
     * Overwrite the observableOrderList with an empty ObservableList.
     */
    private void reinitialiseObservable() {
        observableOrderList = FXCollections.<Order>observableArrayList();
    }
    
    /** 
     * Converts a List of Orders into an ObservableList of Orders and assigns it to the observableOrderList.
     * @param orderList The List of Orders to be converted
     */
    private void convertToObservableFromList(List<Order> orderList) {
        reinitialiseObservable();
        for (Order o : orderList) observableOrderList.add(o);
    }

    /**
     * Creates a List of Orders from the Orders of an ObservableList.
     * @return A List of Orders
     */
    private List<Order> convertFromObservableToList() {
        return new ArrayList<>(observableOrderList);
    }

    /**
     * Getter method for the observableOrderList.
     * @return observableOrderList
     */
    public ObservableList<Order> getObservableOrderList() {
        return this.observableOrderList;
    }

    /**
     * Removes a Order from the observableOrderList.
     * @param index The index of the Order to be removed in the list
     */
    public void removeOrderFromList(int index) {
        this.observableOrderList.remove(index);
    }

    /**
     * Adds a Order to the observableOrderList.
     * @param o The Order to be added to the list
     */
    public void addOrderToList(Order o) {
        this.observableOrderList.add(o);
    }

    /**
     * Adds a Order to the observableOrderList.
     * @param customerId The customerId of the Order to be added to the list
     */
    public void addOrderToList(Integer customerId) {
        this.observableOrderList.add(new Order(++lastId, customerId));
    }

    /**
     * Call the method to save a List of Orders to the List.
     * @param orderList A List of Orders to save
     */
    public void replaceOrderList(List<Order> orderList, int customerId) {
        observableOrderList.removeIf(op -> op.getCustomerId().equals(customerId));
        observableOrderList.addAll(orderList);
    }

    /**
     * Call the method to save a List of Orders to the List.
     * @param orderList A List of Orders to save
     */
    public void replaceOrderList(List<Order> orderList) {
        observableOrderList.clear();
        observableOrderList.addAll(orderList);
    }

    /**
     * Call the method to save the List of Orders to the database.
     * @throws IOException
     */
    public void saveOrdersToDB() throws IOException {
        db.saveToDB(convertFromObservableToList(), "order");
    }

    /**
     * Call the method to load the List of Orders from the database.
     * @throws IOException
     */
    public void loadOrdersFromDB() throws IOException {
        List <Order> dbList = db.loadFromDB("order");
        // If the list is empty, the first Order should have id 0
        if (dbList.isEmpty()) lastId = -1;
        // Otherwise should increment by 1 from the last Order's id
        else lastId = dbList.getLast().getId();
        convertToObservableFromList(dbList);
    }
}
