package controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import domain.Order;
import domain.OrderProduct;
import domain.OrderProductTableRow;
import domain.Product;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.TableView.TableViewSelectionModel;
import model.OrderProductTableRowModel;
import view.OrderMenuView;

/**
 * A class representing the Controller of the Order Menu, following the MVC Architecture.
 * @author Leon Collins Lewsley
 */

public class OrderMenuController {
    private OrderListController orderListController;
    private CustomerOrderController customerOrderController;
    private OrderProductListController orderProductListController;
    private ProductListController productListController;
    private SystemUIController systemUIController;
    private OrderMenuView view;
    private OrderProductTableRowModel model;

    public OrderMenuController(SystemUIController systemUIController,
                                OrderListController orderListController,
                                OrderProductListController orderProductListController,
                                CustomerListController customerListController,
                                ProductListController productListController) {
        this.systemUIController = systemUIController;
        this.orderListController = orderListController;
        this.orderProductListController = orderProductListController;
        this.productListController = productListController;

        model = new OrderProductTableRowModel(orderProductListController.getObservableOrderProductList(),
                                              productListController.getObservableProductList());
        customerOrderController = new CustomerOrderController(orderListController.getObservableOrderList(), 0);
        view = new OrderMenuView(this,
            customerOrderController.getCustomerOrderList(),
            model.getOrderProductTableRowList(),
            customerListController.getObservableCustomerList(),
            productListController.getObservableProductList()
        );
    }

    /** 
     * Get the current Scene root from the View
     * @return The current Scene root
     */
    public Node getSceneRoot() {
        return view.getSceneRoot();
    }

    /**
     * Saves the current orders to the database.
     */
    public void saveOrderToDB() {
        orderListController.replaceOrderList(customerOrderController.getCustomerOrderList());
        orderListController.saveOrdersToDB();
        List<OrderProduct> orderProductList = model.convertTableRowListToOrderProductList();
        orderProductListController.addOrderProductListToList(orderProductList);
        orderProductListController.saveOrderProductsToDB();
    }

    /**
     * Saves the current orders to the database then quits if successful.
     */
    public void saveToDBAndQuit() {
        systemUIController.saveToDBAndQuit();
    }

    /**
     * Removes the Order at the index, retrieved from the selected element in the ComboBox, from the list of Orders.
     */
    public void removeOrderFromList() {
        try {
            TableViewSelectionModel<Order> selectionModel = view.getOrderSelectionModel();
            ObservableList<OrderProductTableRow> orderProductTableRowList = model.getOrderProductTableRowList();
            orderProductTableRowList.forEach(x -> {if (x.getId().equals(selectionModel.getSelectedItem().getId())) removeOrderProductFromTable(x);});
            customerOrderController.removeOrderFromList(selectionModel.getSelectedIndex());
            if (view.getPastMonthCheckBoxState()) {
                view.deleteOrderTableItem(selectionModel.getSelectedIndex());
                view.refreshOrderTable();
            }
        } catch (IndexOutOfBoundsException e) {
            System.err.println("IndexOutOfBoundsException: No Order was selected.");
        } catch (NullPointerException e) {
            System.err.println("NullPointerException: No OrderProduct was selected.");
        } catch (Exception e) {
            systemUIController.switchToErrorScene(e.getStackTrace());
        }
    }

    /**
     * Removes the OrderProduct at the index, retrieved from the selected element in the TableView, from the TableView.
     */
    public void removeOrderProductFromTable() {
        try {
            int index = view.getSelectedOrderProductTableRowIndex();
            if (index == -1) return;    // We can't remove anything if nothing was selected.
            OrderProductTableRow optr = model.getOrderProductFromTable(index);
            BigDecimal newTotal = new BigDecimal(view.getTotalPrice().getText()).subtract(optr.getPrice());
            view.getTotalPrice().setText(newTotal.toString());
            model.removeOrderProductFromTable(index);

            Product removedProduct = productListController.getProductById(optr.getProductId());
            removedProduct.setStock(removedProduct.getStock() + optr.getQuantity());
            removedProduct.setSoldPastMonth(removedProduct.getSoldPastMonth() - optr.getQuantity());
            productListController.refreshTable();
        } catch (NullPointerException e) {
            System.err.println("NullPointerException: No Product was selected.");
        } catch (Exception e) {
            systemUIController.switchToErrorScene(e.getStackTrace());
        }
    }

    /** 
     * Removes the OrderProduct associated with the given OrderProductTableRow.
     */
    public void removeOrderProductFromTable(OrderProductTableRow optr) {
        try {
            BigDecimal newTotal = new BigDecimal(view.getTotalPrice().getText()).subtract(optr.getPrice());
            view.getTotalPrice().setText(newTotal.toString());
            model.removeOrderProductFromTable(optr);

            Product removedProduct = productListController.getProductById(optr.getProductId());
            removedProduct.setStock(removedProduct.getStock() + optr.getQuantity());
            removedProduct.setSoldPastMonth(removedProduct.getSoldPastMonth() - optr.getQuantity());
            productListController.refreshTable();
        } catch (Exception e) {
            systemUIController.switchToErrorScene(e.getStackTrace());
        }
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
     * Reloads the Order ComboBox with a new ObservableList.
     */
    public void resetOrderDropdown() {
        ObservableList<Order> dbOrders;
        try {
            dbOrders = orderListController.loadOrdersFromDB();
            view.setOrderTableItems(dbOrders);
        } catch (Exception e) {
            systemUIController.switchToErrorScene(e.getStackTrace());
        }
    }

    /**
     * Reloads the OrderProduct table with a new ObservableList. The table is cleared and then the selected Order for a particular
     * Customer is loaded into the table.
     */
    public void reloadTable() {
        model.clearOrderProductTableRowList();
        // Get the current selected Order
        try {
            int currentOrderId = view.getSelectedOrder().getId();
            if (currentOrderId < 0) return;
            // Get Products that are a part of that order
            List<OrderProduct> matchingOrderProducts = orderProductListController.getOrderProductsById(currentOrderId);
            // Reset the total price
            BigDecimal newTotal = new BigDecimal("0.00");
            for (OrderProduct op : matchingOrderProducts) {
                // Get the details for each Product in the Order
                Product matchingProduct = productListController.getProductById(op.getProductId());
                // Add the Products of the Order to the table
                model.addOrderProductToTable(op, matchingProduct);
                // Sum up the costs of each Product, factoring in the quantity ordered
                newTotal = newTotal.add(matchingProduct.getPrice().multiply(new BigDecimal(op.getQuantity())));
            }
            // Set the total price
            view.getTotalPrice().setText(newTotal.toString());
            view.refreshOrderProductTable();
        } catch (NullPointerException e) {
            System.err.println("NullPointerException: No Order was selected.");
        } catch (Exception e) {
            systemUIController.switchToErrorScene(e.getStackTrace());
        }
    }

    /**
     * Reloads the OrderProduct table with a new ObservableList. The table is cleared and then the selected Order for a particular
     * Customer is loaded into the table.
     */
    public void reloadTable(Order o) {
        int currentOrderId = o.getId();
        orderProductListController.addOrderProductListToList(model.convertTableRowListToOrderProductList());
        model.clearOrderProductTableRowList();
        // Get the current selected Order
        try {
            // Get Products that are a part of that order
            List<OrderProduct> matchingOrderProducts = orderProductListController.getOrderProductsById(currentOrderId);
            // Reset the total price
            BigDecimal newTotal = new BigDecimal("0.00");
            for (OrderProduct op : matchingOrderProducts) {
                // Get the details for each Product in the Order
                Product matchingProduct = productListController.getProductById(op.getProductId());
                // Add the Products of the Order to the table
                model.addOrderProductToTable(op, matchingProduct);
                // Sum up the costs of each Product, factoring in the quantity ordered
                newTotal = newTotal.add(matchingProduct.getPrice().multiply(new BigDecimal(op.getQuantity())));
            }
            // Set the total price
            view.getTotalPrice().setText(newTotal.toString());
        } catch (NullPointerException e) {
            System.err.println("NullPointerException: No Order was selected.");
        } catch (Exception e) {
            systemUIController.switchToErrorScene(e.getStackTrace());
        }
    }

    public void addOrderProductToTable() {
        try {
            Product newProduct = view.getSelectedProduct();
            if (newProduct.getStock() < 1) {
                String productName = newProduct.getName();
                Alert alert = new Alert(AlertType.WARNING);
                alert.setTitle("No ".concat(productName).concat(" in stock"));
                alert.setHeaderText("Product Out of Stock");
                alert.setContentText("The selected Product \"".concat(productName).concat("\" is out of stock."));
                alert.show();
            }
            else {
                Order order = view.getSelectedOrder();
                model.addOrderProductToTable(order, newProduct);
                BigDecimal newTotal = new BigDecimal(view.getTotalPrice().getText()).add(newProduct.getPrice());
                view.getTotalPrice().setText(newTotal.toString());
                newProduct.decrementStock();
                newProduct.incrementSoldPastMonth();
                productListController.refreshTable();
            }
        } catch (NullPointerException e) {
            System.err.println("NullPointerException: No Product was selected.");
        } catch (Exception e) {
            systemUIController.switchToErrorScene(e.getStackTrace());
        }
    }

    /**
     * Adds an Order to the ObservableList based on the selected Customer.
     */
    public void addOrder() {
        try {
            customerOrderController.addOrder(view.getSelectedCustomer().getId());
            if (view.getPastMonthCheckBoxState()) {
                view.addOrderTableItem(customerOrderController.getCustomerOrderList().getLast());
            }
            view.refreshOrderTable();
        } catch (NullPointerException e) {
            e.printStackTrace();
        } catch (Exception e) {
            systemUIController.switchToErrorScene(e.getStackTrace());
        }
    }

    /**
     * Adds an OrderProduct to the ObservableList based on the input of the form fields.
     */
    public void addOrderProduct() {
        List<String> fields = new ArrayList<String>();
        orderProductListController.addOrderProduct(fields);  
    }

    /**
     * Switch from the main screen to the save prompt screen.
     */
    public void switchToSaveScene() {
        systemUIController.switchToSaveScene();
    }

    /**
     * Reloads the CustomerOrderList with new Orders
     */
    public void reloadCustomerOrderList() {
        // Save OrderProducts in table and clear the table, if it has content
        if (!model.isTableEmpty()) {
            List<OrderProduct> orderProductList = model.convertTableRowListToOrderProductList();
            orderProductListController.addOrderProductListToList(orderProductList);
            model.clearOrderProductTableRowList();
        }
        // Add the current Orders for the Customer to the full Order List
        ObservableList<Order> customerOrderList = customerOrderController.getCustomerOrderList();
        int selectedCustomerId = view.getSelectedCustomer().getId();
        if (!customerOrderList.isEmpty()) orderListController.replaceOrderList(customerOrderList, selectedCustomerId);
        // Reload the Customer's Order List using the full Order List and the Selected Customer's ID
        customerOrderController.reloadCustomerOrderList(orderListController.getObservableOrderList(), selectedCustomerId);
        view.getTotalPrice().setText("0.00");
    }

    public void togglePastMonth() {
        ObservableList<Order> orderList = customerOrderController.getCustomerOrderList();
        if (view.getPastMonthCheckBoxState()) {
            ObservableList<Order> pastMonthOrders = FXCollections.observableArrayList();

            for (Order o : orderList) {
                if (isWithin30Days(o.getDateTime())) pastMonthOrders.add(o);
            }
            view.setOrderTableItems(pastMonthOrders);
        }
        else {
            view.setOrderTableItems(orderList);
        }
    }

    public static boolean isWithin30Days(String date) {
        LocalDate localDate = LocalDate.parse(date, DateTimeFormatter.ISO_LOCAL_DATE);
        return localDate.isAfter(LocalDate.now().minusDays(30));
    }
}