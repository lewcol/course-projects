package controller;

import java.io.IOException;
import java.util.List;

import domain.Order;
import javafx.collections.ObservableList;
import model.OrderListModel;

/**
 * A class representing the Controller of the Order List, following the MVC Architecture.
 * @author Leon Collins Lewsley
 */

public class OrderListController {
    private OrderListModel model;
    private SystemUIController systemUIController;

    public OrderListController(SystemUIController systemUIController) throws IOException {
        this.systemUIController = systemUIController;
        model = new OrderListModel();
        loadOrdersFromDB();
    }

    /**
     * Gets an ObservableList of Orders from the database.
     * @return An ObservableList of Orders
     */
    public ObservableList<Order> getObservableOrderList() {
        return model.getObservableOrderList();
    }

    /**
     * Loads an ObservableList of Orders from the database.
     * @return An ObservableList of Orders
     * @throws IOException
     */
    public ObservableList<Order> loadOrdersFromDB() throws IOException {
        model.loadOrdersFromDB();
        return model.getObservableOrderList();
    }

    /**
     * Saves a List of Orders to the List.
     * @param orderList A List of Orders to save
     */
    public void replaceOrderList(List<Order> orderList, int customerId) {
        model.replaceOrderList(orderList, customerId);
    }

    /**
     * Saves a List of Orders to the List.
     * @param orderList A List of Orders to save
     */
    public void replaceOrderList(List<Order> orderList) {
        model.replaceOrderList(orderList);
    }

    /**
     * Saves the current list of Orders to the database.
     */
    public void saveOrdersToDB() {
        try {
            model.saveOrdersToDB();
        } catch (IOException e) {
            systemUIController.switchToErrorScene(e.getStackTrace());
        }
    }

    /**
     * Adds a Order to the ObservableList based on the selected options
     * @param id The Custome Id of the order to be added
     */
    public void addOrderToList(Integer id) {
        model.addOrderToList(id);
    }

    /**
     * Removes the Order at the index, retrieved from the selected element in the TableView, from the list of Orders.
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
}