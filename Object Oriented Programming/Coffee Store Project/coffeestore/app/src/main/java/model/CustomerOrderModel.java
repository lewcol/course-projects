package model;

import domain.Order;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * A class representing the Model of an Order List for a specific Customer, following the MVC Architecture.
 * @author Leon Collins Lewsley
 */

public class CustomerOrderModel {
    private ObservableList<Order> customerOrderList;
    private Integer lastId;

    public CustomerOrderModel() {
        customerOrderList = FXCollections.<Order>observableArrayList();
        lastId = -1;
    }

    public CustomerOrderModel(ObservableList<Order> observableOrderList, Integer customerId) {
        customerOrderList = FXCollections.<Order>observableArrayList();
        if (!observableOrderList.isEmpty()) {
            lastId = observableOrderList.getLast().getId();
            customerOrderList.addAll(observableOrderList);
            customerOrderList.removeIf(o -> (!o.getCustomerId().equals(customerId)));
        }
        else lastId = -1;
    }

    /**
     * Getter method for the customerOrderList.
     * @return customerOrderList
     */
    public ObservableList<Order> getCustomerOrderList() {
        return this.customerOrderList;
    }

    /**
     * Removes a Order from the customerOrderList.
     * @param index The index of the Order to be removed in the list
     */
    public void removeOrderFromList(int index) {
        this.customerOrderList.remove(index);
    }

    /**
     * Adds a Order to the customerOrderList.
     * @param o The Order to be added to the list
     */
    public void addOrderToList(Order o) {
        this.customerOrderList.add(o);
    }

    /**
     * Adds a Order to the customerOrderList.
     * @param customerId The customerId of the Order to be added to the list
     */
    public void addOrderToList(Integer customerId) {
        this.customerOrderList.add(new Order(++lastId, customerId));
    }

    /**
     * Reloads the CustomerOrderList with new Orders
     * @param observableOrderList The List of all Orders
     * @param customerId The customerId to get the Orders for
     */
    public void reloadCustomerOrderList(ObservableList<Order> observableOrderList, Integer customerId) {
        customerOrderList.clear();
        if (!observableOrderList.isEmpty()) {
            customerOrderList.addAll(observableOrderList);
            customerOrderList.removeIf(o -> (!o.getCustomerId().equals(customerId)));
        }
    }
}
