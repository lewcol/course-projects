package controller;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import domain.Order;
import domain.OrderProduct;
import domain.Product;
import javafx.collections.ObservableList;
import javafx.scene.Node;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import model.ProductListModel;
import view.ProductListView;

/**
 * A class representing the Controller of the Product List, following the MVC Architecture.
 * @author Leon Collins Lewsley
 */

public class ProductListController {
    // Form validity field
    private boolean valid;
    private ProductListModel model;
    private SystemUIController systemUIController;
    private ProductListView view;
    private OrderListController orderListController;
    private OrderProductListController orderProductListController;

    public ProductListController(SystemUIController systemUIController, OrderListController orderListController, OrderProductListController orderProductListController) throws IOException {
        this.systemUIController = systemUIController;
        this.orderListController = orderListController;
        this.orderProductListController = orderProductListController;
        model = new ProductListModel();
        ObservableList<Product> pl = loadProductsFromDB();
        setSoldLastMonth(pl);
        view = new ProductListView(this, pl);
    }

    /**
     * Set the amount of each Product in the List sold in the past 30 days.
     * @param pl The List of Products
     */
    private void setSoldLastMonth(ObservableList<Product> pl) {
        ObservableList<Order> orderList = orderListController.getObservableOrderList();
        ObservableList<OrderProduct> orderProductList = orderProductListController.getObservableOrderProductList();

        for (Product p : pl) {
            int soldLastMonth = 0;

            for (Order o : orderList) {
                // Check if the Order was placed within the past 30 days
                LocalDate date = LocalDate.parse(o.getDateTime(), DateTimeFormatter.ISO_LOCAL_DATE);
                if (date.isAfter(LocalDate.now().minusDays(30))) {
                    // If it was placed within the correct timespan, add the quantity of the Product sold in this Order to the amount sold last month
                    for (OrderProduct op : orderProductList) if (o.getId() == op.getId() && op.getProductId() == p.getId()) {
                        soldLastMonth += op.getQuantity();
                    }
                }
            }

            p.setSoldPastMonth(soldLastMonth);
        }
    }

    /** 
     * Get the current Scene root from the View
     * @return The current Scene root
     */
    public Node getSceneRoot() {
        return view.getSceneRoot();
    }

    /**
     * Gets an ObservableList of Products from the database.
     * @return An ObservableList of Products
     */
    public ObservableList<Product> getObservableProductList() {
        return model.getObservableProductList();
    }

    /**
     * Loads an ObservableList of Products from the database.
     * @return An ObservableList of Products
     * @throws IOException
     */
    public ObservableList<Product> loadProductsFromDB() throws IOException {
        model.loadProductsFromDB();
        return model.getObservableProductList();
    }

    /**
     * Saves the current list of Products to the database.
     */
    public void saveProductsToDB() {
        try {
            model.saveProductsToDB();
        } catch (IOException e) {
            systemUIController.switchToErrorScene(e.getStackTrace());
        }
    }

    /**
     * Saves the current list of Products to the database then quits if successful.
     */
    public void saveToDBAndQuit() {
        systemUIController.saveToDBAndQuit();
    }

    /**
     * Adds a Product to the ObservableList based on the input of the form fields.
     * @param productFields A List of fields representing the attributes of the Product
     */
    public void addProductToList(List<String> productFields) {
        productFields = productFields.stream().map(s -> s.replace("~", "")).toList(); // Filter out CSV delimiter character
        model.addProductToList(productFields.get(0), productFields.get(1), productFields.get(2), new BigDecimal(productFields.get(3)), Integer.parseInt(productFields.get(4)), 0);
    }

    /**
     * Removes the Product at the index, retrieved from the selected element in the TableView, from the list of Products.
     */
    public void removeProductFromList() {
        model.removeProductFromList(view.getSelectedProductIndex());
    }

    /**
     * Loads the CSS stylesheet.
     * @return The URL to the stylesheet as a String
     */
    public String loadStylesheet() {
        ClassLoader loader = Thread.currentThread().getContextClassLoader();
        return loader.getResource("styles.css").toString();
    }

    /**
     * Reloads the table with a new ObservableList.
     */
    public void resetTable() {
        ObservableList<Product> dbProducts;
        try {
            dbProducts = loadProductsFromDB();
            view.setProductTableItems(dbProducts);
        } catch (IOException e) {
            systemUIController.switchToErrorScene(e.getStackTrace());
        }
    }

    /**
     * Clears the fields of the form after form submission.
     */
    public void clearFields() {
        for (Node row : view.getFormChildren()) {
            ((VBox) row).getChildren()
            .stream()
            .filter(n -> n instanceof TextField)
            .forEach(n -> ((TextField) n).setText(""));
        }
    }

    /**
     * Adds a Product to the ObservableList based on the input of the form fields.
     */
    public void addProduct() {
        List<String> fields = new ArrayList<String>();
        for (Node row : view.getFormChildren()) {
            ((VBox) row).getChildren()
            .stream()
            .filter(TextField.class::isInstance)
            .forEach(n -> {
                String f = ((TextField) n).getText();
                if (validateField(f)) {
                    // Field is valid and we can add it
                    fields.add(f);
                    // Reset the style if the error has been resolved
                    n.setStyle("-fx-border-color: #a8a8a8");
                    valid = true;
                }
                else {
                    // Highlight the error and return
                    n.setStyle("-fx-border-color: #ff6363");
                    valid = false;
                }
            });
        }
        if (valid) {
            // Perform extra validations on the price separately
            fields.set(3, validatePriceField(fields.get(3)));
            // Perform extra validations on stock separately
            fields.set(4, validateStockField(fields.get(4)));
            addProductToList(fields);
        }
        clearFields();
    }

    /**
     * Performs input validation on a form field, turning invalid inputs into valid ones where possible
     * @param field The field of the form
     * @return If the field is not empty
     */
    private boolean validateField(String field) {
        // Remove tildes from input as this will break a CSV
        field = field.replace("~", "");
        // Strip whitespace characters
        field = field.strip();
        // After invalid characteristics are removed, if the string is not empty it is valid
        return !field.isEmpty();
    }

    /**
     * Performs input validation on a price field, turning invalid inputs into valid ones where possible
     * @param field The field of the form
     * @return Price string, defaulting to 0.00 if invalid
     */
    private String validatePriceField(String field) {
        // This regex checks if there's any number that can be interpreted as a price in the field
        Pattern pattern = Pattern.compile("([0-9])+\\.?([0-9]){0,2}");
        Matcher matcher = pattern.matcher(field);
        if (matcher.find()) {
            // Return the valid price that is found
            return matcher.group(0);
        }
        // There is no part of the field that can be interpreted as a price, return 0.00 as a default
        else return "0.00";
    }

        /**
     * Performs input validation on a stock field, returning a default of 0 if invalid
     * @param field The field of the form
     * @return Stock string, defaulting to 0 if invalid
     */
    private String validateStockField(String field) {
        // This regex checks if there's any number that can be interpreted as a price in the field
        Pattern pattern = Pattern.compile("([0-9])+");
        Matcher matcher = pattern.matcher(field);
        if (matcher.find()) {
            // Return the valid price that is found
            return matcher.group(0);
        }
        // There is no part of the field that can be interpreted as a price, return 0.00 as a default
        else return "0";
    }

    /**
     * Switch from the main screen to the save prompt screen.
     */
    public void switchToSaveScene() {
        systemUIController.switchToSaveScene();
    }

    /**
     * Gets a Product with a matching id
     * @param id The id of the Product to get
     * @return The Product with the matching id
     */
    public Product getProductById(int id) {
        return model.getProductById(id);
    }

    public void changeStockForSelected() {
        try {
            Integer newStock = Integer.parseInt(view.getValueOfNewStockField().strip());
            Product p = view.getSelectedProduct();
            p.setStock(newStock);
        } catch (NumberFormatException ne) {
            System.err.println("NumberFormatException: The input is not an integer.");
        } catch (NullPointerException np) {
            System.err.println("NullPointerException: No Product was selected.");
        } finally {
            view.clearNewStockField();
            refreshTable();
        }
    }

    /**
     * Refreshes the TableView to accurately display the new state of Products.
     */
    public void refreshTable() {
        view.refreshTable();
    }
}