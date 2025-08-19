package controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import domain.Customer;
import javafx.collections.ObservableList;
import javafx.scene.Node;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import model.CustomerListModel;
import view.CustomerListView;

/**
 * A class representing the Controller of the Customer List, following the MVC Architecture.
 * @author Leon Collins Lewsley
 */

public class CustomerListController {
    // Form validity field
    private boolean valid;
    private SystemUIController systemUIController;
    private CustomerListModel model;
    private CustomerListView view;

    public CustomerListController(SystemUIController systemUIController) throws IOException {
        this.systemUIController = systemUIController;
        model = new CustomerListModel();
        ObservableList<Customer> c = loadCustomersFromDB();
        view = new CustomerListView(this, c);
    }

    /** 
     * Get the root of the current Scene from the View
     * @return The root of current Scene
     */
    public Node getSceneRoot() {
        return view.getSceneRoot();
    }

    /**
     * Gets an ObservableList of Customers from the database.
     * @return An ObservableList of Customers
     */
    public ObservableList<Customer> getObservableCustomerList() {
        return model.getObservableCustomerList();
    }

    /**
     * Loads an ObservableList of Customers from the database.
     * @return An ObservableList of Customers
     * @throws IOException
     */
    public ObservableList<Customer> loadCustomersFromDB() throws IOException {
        model.loadCustomersFromDB();
        return model.getObservableCustomerList();
    }

    /**
     * Saves the current list of Customers to the database.
     */
    public void saveCustomersToDB(){
        try {
            model.saveCustomersToDB();
        } catch (IOException e) {
            systemUIController.switchToErrorScene(e.getStackTrace());
        }
    }

    /**
     * Saves the current list of Customers to the database then quits if successful.
     */
    public void saveToDBAndQuit() {
        systemUIController.saveToDBAndQuit();
    }

    /**
     * Adds a Customer to the ObservableList based on the input of the form fields.
     * @param customerFields A List of fields representing the attributes of the Customer
     */
    public void addCustomerToList(List<String> customerFields) {
        customerFields = customerFields.stream().map(s -> s.replace("~", "")).toList(); // Filter out CSV delimiter character
        model.addCustomerToList(customerFields.get(0), customerFields.get(1), customerFields.get(2), customerFields.get(3), customerFields.get(4));
    }

    /**
     * Removes the Customer at the index, retrieved from the selected element in the TableView, from the list of Customers.
     */
    public void removeCustomerFromList() {
        model.removeCustomerFromList(view.getCustomerTableSelectionModel().getSelectedIndex());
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
        ObservableList<Customer> dbCustomers;
        try {
            dbCustomers = loadCustomersFromDB();
            view.setCustomerTableItems(dbCustomers);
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
            .filter(TextField.class::isInstance)
            .forEach(n -> ((TextField) n).setText(""));
        }
    }


    /**
     * Adds a Customer to the ObservableList based on the input of the form fields.
     */
    public void addCustomer() {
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
        if (valid) addCustomerToList(fields);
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
     * Switch from the main screen to the save prompt screen.
     */
    public void switchToSaveScene() {
        systemUIController.switchToSaveScene();
    }
}