package model;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import dao.DAO;
import dao.DAOSerialize;
import domain.OrderProduct;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * A class representing the Model of the OrderProduct List, following the MVC Architecture.
 * @author Leon Collins Lewsley
 */

public class OrderProductListModel {
    private ObservableList<OrderProduct> observableOrderProductList;
    private DAO db;
    private Integer lastId;

    public OrderProductListModel() {
        db = DAOSerialize.getInstance();
        observableOrderProductList = FXCollections.<OrderProduct>observableArrayList();
    }
   
    /**
     * Overwrite the observableOrderProductList with an empty ObservableList.
     */
    private void reinitialiseObservable() {
        observableOrderProductList = FXCollections.<OrderProduct>observableArrayList();
    }
    
    /** 
     * Converts a List of OrderProducts into an ObservableList of OrderProducts and assigns it to the observableOrderProductList.
     * @param orderList The List of OrderProducts to be converted
     */
    private void convertToObservableFromList(List<OrderProduct> orderList) {
        reinitialiseObservable();
        for (OrderProduct o : orderList) observableOrderProductList.add(o);
    }

    /**
     * Creates a List of OrderProducts from the OrderProducts of an ObservableList.
     * @return A List of OrderProducts
     */
    private List<OrderProduct> convertFromObservableToList() {
        return new ArrayList<>(observableOrderProductList);
    }

    /**
     * Getter method for the observableOrderProductList.
     * @return observableOrderProductList
     */
    public ObservableList<OrderProduct> getObservableOrderProductList() {
        return this.observableOrderProductList;
    }

    /**
     * Removes a OrderProduct from the observableOrderProductList.
     * @param index The index of the OrderProduct to be removed in the list
     */
    public void removeOrderProductFromList(int index) {
        this.observableOrderProductList.remove(index);
    }

    /**
     * Adds a OrderProduct to the observableOrderProductList.
     * @param o The OrderProduct to be added to the list
     */
    public void addOrderProductToList(OrderProduct o) {
        this.observableOrderProductList.add(o);
    }

    /**
     * Adds a OrderProduct to the observableOrderProductList.
     * @param productId The productId of the OrderProduct to be added to the list
     * @param quantity The quantity of the OrderProduct to be added to the list
     */
    public void addOrderProductToList(int productId, int quantity) {
        this.observableOrderProductList.add(new OrderProduct(++lastId, productId, quantity));
    }

    /**
     * Call the method to save the List of OrderProducts to the database.
     * @throws IOException
     */
    public void saveOrderProductsToDB() throws IOException {
        db.saveToDB(convertFromObservableToList(), "orderproduct");
    }

    /**
     * Call the method to save a List of OrderProducts to the List.
     * @param orderProductList A List of OrderProducts to save
     */
    public void addOrderProductListToList(List<OrderProduct> orderProductList) {
        if (!orderProductList.isEmpty()) observableOrderProductList.removeIf(op -> op.getId().equals(orderProductList.getFirst().getId()));
        observableOrderProductList.addAll(orderProductList);
    }

    /**
     * Call the method to load the List of OrderProducts from the database.
     * @throws IOException
     */
    public void loadOrderProductsFromDB() throws IOException {
        List <OrderProduct> dbList = db.loadFromDB("orderproduct");
        // If the list is empty, the first OrderProduct should have id 0
        if (dbList.isEmpty()) lastId = -1;
        // Otherwise should increment by 1 from the last OrderProduct's id
        else lastId = dbList.getLast().getId();
        convertToObservableFromList(dbList);
    }

    /**
     * Gets a List of OrderProducts with a matching Order id
     * @param id The id of the OrderProducts to get
     * @return A list of the OrderProducts with the matching id
     */
    public List<OrderProduct> getOrderProductsById(int id) {
        List<OrderProduct> opList = new ArrayList<OrderProduct>();
        for (OrderProduct op : observableOrderProductList) {
            if (op.getId() == id) opList.add(op);
        }
        return opList;
    }
}
