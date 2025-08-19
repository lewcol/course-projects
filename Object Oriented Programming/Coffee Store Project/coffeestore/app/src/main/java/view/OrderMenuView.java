package view;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import controller.OrderMenuController;
import domain.Customer;
import domain.Order;
import domain.OrderProductTableRow;
import domain.Product;
import javafx.collections.ObservableList;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TableView.TableViewSelectionModel;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Paint;

public class OrderMenuView {

    private BorderPane mainPane;
    private Scene orderMenuScene;
    private ComboBox<Customer> customerDropdown;
    private ComboBox<Product> productDropdown;
    private TableView<OrderProductTableRow> orderProductTableRowTable;
    private TableView<Order> orderTable;
    private Label totalPrice;
    private OrderMenuController controller;
    private ObservableList<Order> observableOrderList;
    private ObservableList<OrderProductTableRow> orderProductTableRowList;
    private ObservableList<Customer> observableCustomerList;
    private ObservableList<Product> observableProductList;
    private CheckBox pastMonthCheckBox;

    public OrderMenuView(OrderMenuController orderMenuController, ObservableList<Order> observableOrderList,
            ObservableList<OrderProductTableRow> orderProductTableRowList, ObservableList<Customer> observableCustomerList,
            ObservableList<Product> observableProductList) {

        this.controller = orderMenuController;
        this.observableOrderList = observableOrderList;
        this.orderProductTableRowList = orderProductTableRowList;
        this.observableCustomerList = observableCustomerList;
        this.observableProductList = observableProductList;

        mainPane = createMainScreen();
        orderMenuScene = new Scene(mainPane, 1280, 960);
        setStyles();
    }
    
    /** 
     * Create the main screen of the order menu view.
     * @return BorderPane
     */
    private BorderPane createMainScreen() {
        Label tableTitle = new Label("Order Menu");
        tableTitle.setTextFill(Paint.valueOf("#FFFFFF"));

        Label customerLabel = new Label("Select Customer:");
        customerDropdown = new ComboBox<Customer>(observableCustomerList);
        customerDropdown.setOnAction(_ -> controller.reloadCustomerOrderList());
        VBox customerSelection = new VBox();
        customerSelection.getChildren().addAll(customerLabel, customerDropdown);
        customerSelection.setId("customer-selection");

        createOrderTable();

        Button addButton = new Button("Add New Order");
        addButton.setOnAction(_ -> controller.addOrder());
        Button removeButton = new Button("Remove Order");
        removeButton.setOnAction(_ -> controller.removeOrderFromList());
        pastMonthCheckBox = new CheckBox("Past 30 Days Only");
        pastMonthCheckBox.setOnAction(_ -> controller.togglePastMonth());

        HBox orderButtons = new HBox(addButton, removeButton, pastMonthCheckBox);

        Label productLabel = new Label("Select Product:");
        productDropdown = new ComboBox<Product>(observableProductList);
        productDropdown.getSelectionModel().selectFirst();
        VBox productSelection = new VBox();
        productSelection.getChildren().addAll(productLabel, productDropdown);
        productSelection.setId("product-selection");

        Button addProductButton = new Button("Add New Product");
        addProductButton.setOnAction(_ -> controller.addOrderProductToTable());
        Button removeProductButton = new Button("Remove from Order");
        removeProductButton.setOnAction(_ -> controller.removeOrderProductFromTable());
        HBox productButtons = new HBox(addProductButton, removeProductButton);

        createOrderProductTable();

        Label totalLabel = new Label("Total: €");
        totalLabel.setId("total-label");
        totalPrice = new Label("0.00");
        totalPrice.setId("total-price");
        HBox total = new HBox(totalLabel, totalPrice);

        VBox centerBox = new VBox(customerSelection, orderTable, orderButtons, productSelection, productButtons, orderProductTableRowTable, total);

        Button saveButton = new Button("Save");
        saveButton.setOnAction(_ -> controller.saveOrderToDB());
        Button exitButton = new Button("Exit");
        exitButton.setOnAction(_ -> controller.switchToSaveScene());
        HBox bottomButtonRow = new HBox();
        bottomButtonRow.getChildren().addAll(saveButton, exitButton);
        bottomButtonRow.setId("bottom-buttons");
        bottomButtonRow.setSpacing(5);
        
        BorderPane bp = new BorderPane();
        bp.setTop(tableTitle);
        bp.getTop().setId("pane-top");
        bp.setCenter(centerBox);
        bp.getCenter().setId("pane-center");
        bp.setBottom(bottomButtonRow);
        bp.getBottom().setId("pane-bottom");
        return bp;
    }

    /**
     * Creates the Table of Orders.
     * @return A TableView representing the ObservableList in a tabular form
     */
    private void createOrderTable() {
        orderTable = new TableView<Order>();
        List<TableColumn<Order, ?>> tableColumns = new ArrayList<TableColumn<Order, ?>>();

        TableColumn<Order, Integer> idColumn = new TableColumn<Order, Integer>("Order ID");
        idColumn.setCellValueFactory(new PropertyValueFactory<Order, Integer>("id"));
        idColumn.prefWidthProperty().bind(orderTable.widthProperty().multiply(0.15));
        tableColumns.add(idColumn);

        TableColumn<Order, String> dateColumn = new TableColumn<Order, String>("Order Date and Time");
        dateColumn.setCellValueFactory(new PropertyValueFactory<Order, String>("dateTime"));
        dateColumn.prefWidthProperty().bind(orderTable.widthProperty().multiply(0.85));
        tableColumns.add(dateColumn);

        orderTable.getColumns().addAll(tableColumns);
        orderTable.getSortOrder().add(dateColumn);
        orderTable.setItems(observableOrderList);
    }

    /**
     * Creates the Table of OrderProductTableRows.
     * @return A TableView representing the ObservableList in a tabular form
     */
    private void createOrderProductTable() {
        orderProductTableRowTable = new TableView<OrderProductTableRow>();
        List<TableColumn<OrderProductTableRow, ?>> tableColumns = new ArrayList<TableColumn<OrderProductTableRow, ?>>();

        TableColumn<OrderProductTableRow, Integer> idColumn = new TableColumn<OrderProductTableRow, Integer>("Product ID");
        idColumn.setCellValueFactory(new PropertyValueFactory<OrderProductTableRow, Integer>("productId"));
        idColumn.prefWidthProperty().bind(orderProductTableRowTable.widthProperty().multiply(0.15));
        tableColumns.add(idColumn);

        TableColumn<OrderProductTableRow, String> nameColumn = new TableColumn<OrderProductTableRow, String>("Name");
        nameColumn.setCellValueFactory(new PropertyValueFactory<OrderProductTableRow, String>("name"));
        nameColumn.prefWidthProperty().bind(orderProductTableRowTable.widthProperty().multiply(0.15));
        tableColumns.add(nameColumn);

        TableColumn<OrderProductTableRow, String> originCountryColumn = new TableColumn<OrderProductTableRow, String>("Origin Country");
        originCountryColumn.setCellValueFactory(new PropertyValueFactory<OrderProductTableRow, String>("originCountry"));
        originCountryColumn.prefWidthProperty().bind(orderProductTableRowTable.widthProperty().multiply(0.15));
        tableColumns.add(originCountryColumn);

        TableColumn<OrderProductTableRow, String> typeColumn = new TableColumn<OrderProductTableRow, String>("Type");
        typeColumn.setCellValueFactory(new PropertyValueFactory<OrderProductTableRow, String>("type"));
        typeColumn.prefWidthProperty().bind(orderProductTableRowTable.widthProperty().multiply(0.15));
        tableColumns.add(typeColumn);

        TableColumn<OrderProductTableRow, BigDecimal> priceColumn = new TableColumn<OrderProductTableRow, BigDecimal>("Price (€)");
        priceColumn.setCellValueFactory(new PropertyValueFactory<OrderProductTableRow, BigDecimal>("price"));
        priceColumn.prefWidthProperty().bind(orderProductTableRowTable.widthProperty().multiply(0.15));
        tableColumns.add(priceColumn);

        TableColumn<OrderProductTableRow, Number> quantityColumn = new TableColumn<OrderProductTableRow, Number>("Quantity");
        quantityColumn.setCellValueFactory(cell -> cell.getValue().quantityProperty());
        quantityColumn.prefWidthProperty().bind(orderProductTableRowTable.widthProperty().multiply(0.2495));
        tableColumns.add(quantityColumn);

        orderProductTableRowTable.getColumns().addAll(tableColumns);
        orderProductTableRowTable.setItems(orderProductTableRowList);
    }

    /**
     * Loads the CSS stylesheet.
     */
    private void setStyles() {
        orderMenuScene.getStylesheets().add(controller.loadStylesheet());
    }

    /**
     * Getter method for the current Scene.
     * @return productListScene
     */
    public Node getSceneRoot() {
        return mainPane;
    }

    /**
     * Gets the currently selected Customer from the dropdown.
     * @return The selected Customer from the dropdown.
     */
    public Customer getSelectedCustomer() {
        return customerDropdown.getSelectionModel().getSelectedItem();
    }

    /**
     * Gets the currently selected Customer from the dropdown.
     * @return The index of the selected Customer from the dropdown.
     */
    public int getSelectedCustomerIndex() {
        return customerDropdown.getSelectionModel().getSelectedIndex();
    }

    /**
     * Gets the currently selected Order from the Table.
     * @return The selected Order from the Table.
     */
    public Order getSelectedOrder() {
        return orderTable.getSelectionModel().getSelectedItem();
    }

    /**
     * Gets the index of the currently selected Order from the Table.
     * @return The index of the selected Order from the Table.
     */
    public int getSelectedOrderIndex() {
        return orderTable.getSelectionModel().getSelectedIndex();
    }

    /**
     * Gets the selection model for the Order table.
     * @return The Order table selection model.
     */
    public TableViewSelectionModel<Order> getOrderSelectionModel() {
        return orderTable.getSelectionModel();
    }

    /**
     * Returns true if the pastMonthCheckBox is checked, otherwise returns false
     * @return True if the CheckBox is checked, otherwise false
     */
    public boolean getPastMonthCheckBoxState() {
        return pastMonthCheckBox.isSelected();
    }

    /**
     * Gets the currently selected Product from the dropdown.
     * @return The selected Order from the dropdown.
     */
    public Product getSelectedProduct() {
        return productDropdown.getSelectionModel().getSelectedItem();
    }

    /**
     * Gets the index of the currently selected Product from the dropdown.
     * @return The index of the selected Product from the dropdown.
     */
    public int getSelectedProductIndex() {
        return productDropdown.getSelectionModel().getSelectedIndex();
    }

    /**
     * Gets the currently selected OrderProductTableRow from the Table.
     * @return The selected OrderProductTableRow from the Table.
     */
    public OrderProductTableRow getSelectedOrderProductTableRow() {
        return orderProductTableRowTable.getSelectionModel().getSelectedItem();
    }

    /**
     * Gets the index of the currently selected OrderProductTableRow from the Table.
     * @return The index of the selected OrderProductTableRow from the Table.
     */
    public int getSelectedOrderProductTableRowIndex() {
        return orderProductTableRowTable.getSelectionModel().getSelectedIndex();
    }

    /**
     * Gets the total price Label.
     * @return The Label representing the total price.
     */
    public Label getTotalPrice() {
        return totalPrice;
    }

    /**
     * Sets the items contained within the Order TableView
     * @param ol The new ObservableList of Orders to be displayed within the table
     */
    public void setOrderTableItems(ObservableList<Order> ol) {
        orderTable.setItems(ol);
    }

    /**
     * Deletes the item at the given integer index from the OrderTable
     * @param selectedIndex The index of the item to be deleted from the table
     */
    public void deleteOrderTableItem(int selectedIndex) {
        orderTable.getItems().remove(selectedIndex);
    }

    /**
     * Refreshes the Order table
     */
    public void refreshOrderTable() {
        orderTable.refresh();
    }

    public void addOrderTableItem(Order newOrder) {
        orderTable.getItems().add(newOrder);
    }

    /**
     * Refreshes the OrderProduct table
     */
    public void refreshOrderProductTable() {
        orderProductTableRowTable.refresh();
    }
}
