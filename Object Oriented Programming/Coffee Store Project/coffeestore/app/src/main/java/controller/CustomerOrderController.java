package controller;

import domain.Order;
import javafx.collections.ObservableList;
import model.CustomerOrderModel;

/**
 * A class representing the Controller of an Order List for a specific Customer, following the MVC Architecture.
 * @author Leon Collins Lewsley
 */

public class CustomerOrderController {
    private CustomerOrderModel model;

    public CustomerOrderController() {
        model = new CustomerOrderModel();
    }

    public CustomerOrderController(ObservableList<Order> observableOrderList, Integer customerId) {
        model = new CustomerOrderModel(observableOrderList, customerId);
    }

    /**
     * Gets an ObservableList of Orders for the Customer from the database.
     * @return An ObservableList of Orders
     */
    public ObservableList<Order> getCustomerOrderList() {
        return model.getCustomerOrderList();
    }

    /**
     * Adds a Order to the ObservableList based on the input of the form fields.
     * @param id The id of the Customer whose Order is to be added to the List
     */
    public void addOrderToList(Integer id) {
        model.addOrderToList(id);
    }

    /**
     * Removes the Order at the index, retrieved from the selected element in the ComboBox, from the list of Orders.
     * @param index The index of the Order in the list
     */
    public void removeOrderFromList(int index) {
        model.removeOrderFromList(index);
    }

    /**
     * Adds a Order to the ObservableList based on the input of the form fields.
     */
    public void addOrder(Integer id) {
        addOrderToList(id); 
    }

    /**
     * Reloads the CustomerOrderList with new Orders
     * @param observableOrderList The List of all Orders
     * @param customerId The customerId to get the Orders for
     */
    public void reloadCustomerOrderList(ObservableList<Order> observableOrderList, Integer customerId) {
        model.reloadCustomerOrderList(observableOrderList, customerId);
    }
}