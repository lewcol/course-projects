package view;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import controller.ProductListController;
import domain.Product;
import javafx.collections.ObservableList;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Paint;

/**
 * A class representing the View of the Product List, following the MVC Architecture.
 * @author Leon Collins Lewsley
 */

public class ProductListView {
    
    private BorderPane mainPane;
    private Scene productListScene;
    private TableView<Product> productTable;
    private VBox form;
    private ProductListController controller;
    private TextField newStockInput;

    public ProductListView(ProductListController controller, ObservableList<Product> productList) {
        this.controller = controller;

        mainPane = createMainScreen(productList);
        productListScene = new Scene(mainPane, 1280, 960);
        setStyles();
    }
    
    /** 
     * Create the main screen of the product records view.
     * @param productList An ObservableList of Products.
     * @return BorderPane
     */
    private BorderPane createMainScreen(ObservableList<Product> productList) {
        Label tableTitle = new Label("Product Records");
        tableTitle.setTextFill(Paint.valueOf("#FFFFFF"));

        Button addProductButton = new Button("Add");
        addProductButton.setOnAction(_ -> controller.addProduct());
        Button removeProductButton = new Button("Remove");
        removeProductButton.setOnAction(_ -> controller.removeProductFromList());
        HBox tableButtons = new HBox();
        tableButtons.getChildren().addAll(addProductButton, removeProductButton);
        tableButtons.setId("table-buttons");

        form = new VBox();
        form.getChildren().addAll(createForm());
        form.setId("form");
        productTable = createTable(productList);
        productTable.setId("table");

        HBox changeStockBox = new HBox(5);
        newStockInput = new TextField();
        Button changeStockButton = new Button("Change Stock for Selected");
        changeStockButton.setOnAction(_ -> controller.changeStockForSelected());
        changeStockBox.getChildren().addAll(newStockInput, changeStockButton);

        VBox formTableBox = new VBox();
        formTableBox.getChildren().addAll(form, tableButtons, productTable, changeStockBox);

        Button saveButton = new Button("Save");
        saveButton.setOnAction(_ -> controller.saveProductsToDB());
        Button loadButton = new Button("Load");
        loadButton.setOnAction(_ -> controller.resetTable());
        Button exitButton = new Button("Exit");
        exitButton.setOnAction(_ -> controller.switchToSaveScene());
        HBox bottomButtonRow = new HBox();
        bottomButtonRow.getChildren().addAll(saveButton, loadButton, exitButton);
        bottomButtonRow.setId("bottom-buttons");
        bottomButtonRow.setSpacing(5);
        

        BorderPane bp = new BorderPane();
        bp.setTop(tableTitle);
        bp.getTop().setId("pane-top");
        bp.setCenter(formTableBox);
        bp.getCenter().setId("pane-center");
        bp.setBottom(bottomButtonRow);
        bp.getBottom().setId("pane-bottom");
        return bp;
    }

    /**
     * Create the Nodes which comprise the form of the main screen.
     * @return The Nodes of the form
     */
    private List<Node> createForm() {
        List<Node> formNodes = new ArrayList<Node>();

        VBox nameRow = new VBox();
        Label nameLabel = new Label("Name: ");
        nameLabel.setTextFill(Paint.valueOf("#FFFFFF"));
        TextField nameInput = new TextField();
        nameRow.getChildren().addAll(nameLabel, nameInput);
        formNodes.add(nameRow);

        VBox originCountryRow = new VBox();
        Label originCountryLabel = new Label("Origin Country: ");
        originCountryLabel.setTextFill(Paint.valueOf("#FFFFFF"));
        TextField originCountryInput = new TextField();
        originCountryRow.getChildren().addAll(originCountryLabel, originCountryInput);
        formNodes.add(originCountryRow);

        VBox typeRow = new VBox();
        Label typeLabel = new Label("Type: ");
        typeLabel.setTextFill(Paint.valueOf("#FFFFFF"));
        TextField typeInput = new TextField();
        typeRow.getChildren().addAll(typeLabel, typeInput);
        formNodes.add(typeRow);

        VBox priceRow = new VBox();
        Label priceLabel = new Label("Price (€): ");
        priceLabel.setTextFill(Paint.valueOf("#FFFFFF"));
        TextField priceInput = new TextField();
        typeRow.getChildren().addAll(priceLabel, priceInput);
        formNodes.add(priceRow);

        VBox stockRow = new VBox();
        Label stockLabel = new Label("Stock: ");
        stockLabel.setTextFill(Paint.valueOf("#FFFFFF"));
        TextField stockInput = new TextField();
        typeRow.getChildren().addAll(stockLabel, stockInput);
        formNodes.add(stockRow);

        return formNodes;
    }

    /**
     * Creates the Table of Products.
     * @param productList The ObservableList of Products
     * @return A TableView representing the ObservableList in a tabular form
     */
    private TableView<Product> createTable(ObservableList<Product> productList) {

        TableView<Product> productTable = new TableView<Product>();
        List<TableColumn<Product, ?>> tableColumns = new ArrayList<TableColumn<Product, ?>>();

        TableColumn<Product, Integer> idColumn = new TableColumn<Product, Integer>("ID");
        idColumn.setCellValueFactory(new PropertyValueFactory<Product, Integer>("id"));
        idColumn.prefWidthProperty().bind(productTable.widthProperty().multiply(0.1));
        tableColumns.add(idColumn);

        TableColumn<Product, String> nameColumn = new TableColumn<Product, String>("Name");
        nameColumn.setCellValueFactory(new PropertyValueFactory<Product, String>("name"));
        nameColumn.prefWidthProperty().bind(productTable.widthProperty().multiply(0.15));
        tableColumns.add(nameColumn);

        TableColumn<Product, String> originCountryColumn = new TableColumn<Product, String>("Origin Country");
        originCountryColumn.setCellValueFactory(new PropertyValueFactory<Product, String>("originCountry"));
        originCountryColumn.prefWidthProperty().bind(productTable.widthProperty().multiply(0.15));
        tableColumns.add(originCountryColumn);

        TableColumn<Product, String> typeColumn = new TableColumn<Product, String>("Type");
        typeColumn.setCellValueFactory(new PropertyValueFactory<Product, String>("type"));
        typeColumn.prefWidthProperty().bind(productTable.widthProperty().multiply(0.15));
        tableColumns.add(typeColumn);

        TableColumn<Product, BigDecimal> priceColumn = new TableColumn<Product, BigDecimal>("Price (€)");
        priceColumn.setCellValueFactory(new PropertyValueFactory<Product, BigDecimal>("price"));
        priceColumn.prefWidthProperty().bind(productTable.widthProperty().multiply(0.1));
        tableColumns.add(priceColumn);

        TableColumn<Product, Integer> stockColumn = new TableColumn<Product, Integer>("Stock");
        stockColumn.setCellValueFactory(new PropertyValueFactory<Product, Integer>("stock"));
        stockColumn.prefWidthProperty().bind(productTable.widthProperty().multiply(0.1));
        tableColumns.add(stockColumn);

        TableColumn<Product, Integer> soldPastMonthColumn = new TableColumn<Product, Integer>("No. Sold Past Month");
        soldPastMonthColumn.setCellValueFactory(new PropertyValueFactory<Product, Integer>("soldPastMonth"));
        soldPastMonthColumn.prefWidthProperty().bind(productTable.widthProperty().multiply(0.245));
        tableColumns.add(soldPastMonthColumn);

        productTable.getColumns().addAll(tableColumns);
        productTable.setItems(productList);
        productTable.getSortOrder().add(nameColumn);
        return productTable;
    }

    /**
     * Gets the currently selected Product from the Table.
     * @return The selected Product from the Table.
     */
    public Product getSelectedProduct() {
        return productTable.getSelectionModel().getSelectedItem();
    }

    /**
     * Refreshes the TableView to accurately display the new state of Products.
     */
    public void refreshTable() {
        productTable.refresh();
    }

    /**
     * Gets the current text value of the new stock value input
     * @return The text of the TextField
     */
    public String getValueOfNewStockField() {
        return newStockInput.getText();
    }

    /**
     * Clear the new stock TextField
     */
    public void clearNewStockField() {
        newStockInput.clear();
    }

    /**
     * Loads the CSS stylesheet.
     */
    private void setStyles() {
        productListScene.getStylesheets().add(controller.loadStylesheet());
    }

    /**
     * Getter method for the current Scene.
     * @return productListScene
     */
    public Node getSceneRoot() {
        return mainPane;
    }

    /**
     * Gets the index of the selected Product in the table
     * @return Index of the selected Product
     */
    public int getSelectedProductIndex() {
        return productTable.getSelectionModel().getSelectedIndex();
    }

    /**
     * Sets the items stored in the Product table
     * @param dbCustomers The Products to be stored in the table
     */
    public void setProductTableItems(ObservableList<Product> dbProducts) {
        productTable.setItems(dbProducts);
    }

    /**
     * Gets the child Nodes of the form
     * @return A List of Nodes that are children of the form
     */
    public List<Node> getFormChildren() {
        return form.getChildren();
    }
}