package controller;

import java.io.IOException;

import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;
import view.SystemUIView;

public class SystemUIController {
    private SystemUIView view;
    private ProductListController productListController;
    private CustomerListController customerListController;
    private OrderMenuController orderMenuController;
    private OrderListController orderListController;
    private OrderProductListController orderProductListController;

    public SystemUIController() {
        try {
            customerListController = new CustomerListController(this);
            orderListController = new OrderListController(this);
            orderProductListController = new OrderProductListController(this);
            productListController = new ProductListController(this, orderListController, orderProductListController);
            orderMenuController = new OrderMenuController(this, orderListController, orderProductListController, customerListController, productListController);
            view = new SystemUIView(this, false);
        } catch (IOException e) {
            view = new SystemUIView(this, true);
            switchToErrorScene(e.getStackTrace());
        }
    }

    /**
     * Saves the current list of Products to the database then quits if successful.
     */
    public void saveToDBAndQuit() {
        productListController.saveProductsToDB();
        customerListController.saveCustomersToDB();
        orderMenuController.saveOrderToDB();
        System.exit(0);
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
     * Get the current Scene from the View
     * @return The current Scene
     */
    public Scene getScene() {
        return view.getScene();
    }

    /**
     * Switch from the main screen to the save prompt screen.
     */
    public void switchToSaveScene() {
        view.setSceneRoot(view.getSaveBox());
    }

    /**
     * Switch from the main screen to display the error screen. Includes the stack trace in the error screen.
     * @param stackTrace The stack trace of the exception which occured.
     */
    public void switchToErrorScene(StackTraceElement[] stackTrace) {
        VBox errorBox = view.getErrorBox();
        view.setSystemUISceneRoot(view.getErrorBox());
        TextArea t = (TextArea) errorBox.getChildren().get(1);

        String st = "";
        for (StackTraceElement s : stackTrace) {
            st += s.toString() + "\n";
        }

        t.setText(st);
    }

    /**
     * Gets the root Node of the Scene for the Customers panel
     * @return The Customers panel Scene root
     */
    public Node getCustomerSceneRoot() {
        return customerListController.getSceneRoot();
    }

    /**
     * Gets the Scene for the maintenance panel
     * @return The Products panel Scene root
     */
    public Node getProductSceneRoot() {
        return productListController.getSceneRoot();
    }

    /**
     * Gets the root Node of the Scene for the Order Menu panel
     * @return The Order Menu panel Scene root
     */
    public Node getOrderMenuSceneRoot() {
        return orderMenuController.getSceneRoot();
    }
}
