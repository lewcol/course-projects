package model;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import dao.DAO;
import dao.DAOSerialize;
import domain.Product;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * A class representing the Model of the Product List, following the MVC Architecture.
 * @author Leon Collins Lewsley
 */

public class ProductListModel {
    private ObservableList<Product> observableProductList;
    private DAO db;
    private Integer lastId;

    public ProductListModel() {
        db = DAOSerialize.getInstance();
        observableProductList = FXCollections.<Product>observableArrayList();
    }
   
    /**
     * Overwrite the observableProductList with an empty ObservableList.
     */
    private void reinitialiseObservable() {
        observableProductList = FXCollections.<Product>observableArrayList();
    }
    
    /** 
     * Converts a List of Products into an ObservableList of Products and assigns it to the observableProductList.
     * @param prodList The List of Products to be converted
     */
    private void convertToObservableFromList(List<Product> prodList) {
        reinitialiseObservable();
        for (Product p : prodList) observableProductList.add(p);
    }

    /**
     * Creates a List of Products from the Products of an ObservableList.
     * @return A List of Products
     */
    private List<Product> convertFromObservableToList() {
        return new ArrayList<>(observableProductList);
    }

    /**
     * Getter method for the observableProductList.
     * @return observableProductList
     */
    public ObservableList<Product> getObservableProductList() {
        return this.observableProductList;
    }

    /**
     * Removes a Product from the observableProductList.
     * @param index The index of the Product to be removed in the list
     */
    public void removeProductFromList(int index) {
        if (index > -1) this.observableProductList.remove(index);
        else System.err.println("Index Out of Bounds: No Product was selected.");
    }

    /**
     * Adds a Product to the observableProductList.
     * @param p The Product to be added to the list
     */
    public void addProductToList(Product p) {
        this.observableProductList.add(p);
    }

    /**
     * Adds a Product to the observableProductList.
     * @param name The name of the Product to be added to the list
     * @param originCountry The origin country of the Product to be added to the list
     * @param type The type of the Product to be added to the list
     */
    public void addProductToList(String name, String originCountry, String type, BigDecimal price, Integer stock, Integer soldPastMonth) {
        this.observableProductList.add(new Product(++lastId, name, originCountry, type, price, stock, soldPastMonth));
    }

    /**
     * Call the method to save the List of Products to the database.
     * @throws IOException
     */
    public void saveProductsToDB() throws IOException {
        db.saveToDB(convertFromObservableToList(), "product");
    }

    /**
     * Call the method to load the List of Products from the database.
     * @throws IOException
     */
    public void loadProductsFromDB() throws IOException {
        List <Product> dbList = db.loadFromDB("product");
        // If the list is empty, the first Product should have id 0
        if (dbList.isEmpty()) lastId = -1;
        // Otherwise should increment by 1 from the last Product's id
        else lastId = dbList.getLast().getId();
        convertToObservableFromList(dbList);
    }

    /**
     * Gets a Product with a matching id
     * @param id The id of the Product to get
     * @return The Product with the matching id
     */
    public Product getProductById(int id) {
        for (Product p : observableProductList) if (p.getId() == id) return p;
        return null;
    }
}
