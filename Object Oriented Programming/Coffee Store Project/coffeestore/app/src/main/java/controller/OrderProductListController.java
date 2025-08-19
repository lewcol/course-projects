package controller;

import java.io.IOException;
import java.util.List;

import domain.OrderProduct;
import javafx.collections.ObservableList;
import model.OrderProductListModel;

/**
 * A class representing the Controller of the OrderProduct List, following the MVC Architecture.
 * @author Leon Collins Lewsley
 */

public class OrderProductListController {
    private OrderProductListModel model;
    private SystemUIController systemUIController;

    public OrderProductListController(SystemUIController systemUIController) throws IOException {
        this.systemUIController = systemUIController;
        model = new OrderProductListModel();
        loadOrderProductsFromDB();
    }

    /**
     * Gets an ObservableList of OrderProducts from the database.
     * @return An ObservableList of OrderProducts
     */
    public ObservableList<OrderProduct> getObservableOrderProductList() {
        return model.getObservableOrderProductList();
    }

    /**
     * Loads an ObservableList of OrderProducts from the database.
     * @return An ObservableList of OrderProducts
     * @throws IOException
     */
    public ObservableList<OrderProduct> loadOrderProductsFromDB() throws IOException {
        model.loadOrderProductsFromDB();
        return model.getObservableOrderProductList();
    }

    /**
     * Saves the current list of OrderProducts to the database.
     */
    public void saveOrderProductsToDB() {
        try {
            model.saveOrderProductsToDB();
        } catch (IOException e) {
            systemUIController.switchToErrorScene(e.getStackTrace());
        }
    }

    /**
     * Saves a List of OrderProducts to the List.
     * @param orderProductList A List of OrderProducts to save
     */
    public void addOrderProductListToList(List<OrderProduct> orderProductList) {
        model.addOrderProductListToList(orderProductList);
    }

    /**
     * Adds a OrderProduct to the ObservableList based on the input of the form fields.
     * @param orderProductFields A List of fields representing the attributes of the OrderProduct
     */
    public void addOrderProductToList(List<String> orderProductFields) {
        orderProductFields = orderProductFields.stream().map(s -> s.replace("~", "")).toList(); // Filter out CSV delimiter character
        model.addOrderProductToList(Integer.parseInt(orderProductFields.get(0)), Integer.parseInt(orderProductFields.get(1)));
    }

    /**
     * Removes the OrderProduct at the index, retrieved from the selected element in the TableView, from the list of OrderProducts.
     * @param index The index of the OrderProduct in the list
     */
    public void removeOrderProductFromList(int index) {
        model.removeOrderProductFromList(index);
    }

    /**
     * Adds a OrderProduct to the ObservableList based on the input of the form fields.
     */
    public void addOrderProduct(List<String> fields) {
        validateFields(fields);
        addOrderProductToList(fields); 
    }

    /**
     * Performs input validation on the form fields, turning invalid inputs into valid ones
     * @param fields The fields of the form
     */
    private void validateFields(List<String> fields) {
        // Remove tildes from input as this will break the CSV
        for (String f : fields) f.replaceAll("~", "");
    }

    /**
     * Gets a List of OrderProducts with a matching Order id
     * @param id The id of the OrderProducts to get
     * @return A list of the OrderProducts with the matching id
     */
    public List<OrderProduct> getOrderProductsById(int id) {
        return model.getOrderProductsById(id);
    }
}