package view;

import java.util.ArrayList;
import java.util.List;

import controller.CustomerListController;
import domain.Customer;
import javafx.collections.ObservableList;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.SelectionModel;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Paint;

/**
 * A class representing the View of the Customer List, following the MVC Architecture.
 * @author Leon Collins Lewsley
 */

public class CustomerListView {
    
    private BorderPane mainPane;
    private Scene customerListScene;
    private TableView<Customer> customerTable;
    private VBox form;
    private CustomerListController controller;

    public CustomerListView(CustomerListController controller, ObservableList<Customer> customerList) {
        this.controller = controller;

        mainPane = createMainScreen(customerList);
        customerListScene = new Scene(mainPane, 1280, 960);
        setStyles();
    }

    
    /** 
     * Create the main screen of the customer records view.
     * @param customerList An ObservableList of Customers.
     * @return BorderPane
     */
    private BorderPane createMainScreen(ObservableList<Customer> customerList) {
        Label tableTitle = new Label("Customer Records");
        tableTitle.setTextFill(Paint.valueOf("#FFFFFF"));

        Button addCustomerButton = new Button("Add");
        addCustomerButton.setOnAction(_ -> controller.addCustomer());
        Button removeCustomerButton = new Button("Remove");
        removeCustomerButton.setOnAction(_ -> controller.removeCustomerFromList());
        HBox tableButtons = new HBox();
        tableButtons.getChildren().addAll(addCustomerButton, removeCustomerButton);
        tableButtons.setId("table-buttons");

        form = new VBox();
        form.getChildren().addAll(createForm());
        form.setId("form");
        customerTable = createTable(customerList);
        customerTable.setId("table");
        VBox formTableBox = new VBox();
        formTableBox.getChildren().addAll(form, tableButtons, customerTable);

        Button saveButton = new Button("Save");
        saveButton.setOnAction(_ -> controller.saveCustomersToDB());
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

        VBox fNameRow = new VBox();
        Label fNameLabel = new Label("First Name: ");
        fNameLabel.setTextFill(Paint.valueOf("#FFFFFF"));
        TextField fNameInput = new TextField();
        fNameRow.getChildren().addAll(fNameLabel, fNameInput);
        formNodes.add(fNameRow);

        VBox lNameRow = new VBox();
        Label lNameLabel = new Label("Last Name: ");
        lNameLabel.setTextFill(Paint.valueOf("#FFFFFF"));
        TextField lNameInput = new TextField();
        lNameRow.getChildren().addAll(lNameLabel, lNameInput);
        formNodes.add(lNameRow);

        VBox emailRow = new VBox();
        Label emailLabel = new Label("Email: ");
        emailLabel.setTextFill(Paint.valueOf("#FFFFFF"));
        TextField emailInput = new TextField();
        emailRow.getChildren().addAll(emailLabel, emailInput);
        formNodes.add(emailRow);

        VBox telRow = new VBox();
        Label telLabel = new Label("Phone Number: ");
        telLabel.setTextFill(Paint.valueOf("#FFFFFF"));
        TextField telInput = new TextField();
        telRow.getChildren().addAll(telLabel, telInput);
        formNodes.add(telRow);

        VBox addressRow = new VBox();
        Label addressLabel = new Label("Address: ");
        addressLabel.setTextFill(Paint.valueOf("#FFFFFF"));
        TextField addressInput = new TextField();
        addressRow.getChildren().addAll(addressLabel, addressInput);
        formNodes.add(addressRow);

        return formNodes;
    }

    /**
     * Creates the Table of Customers.
     * @param customerList The ObservableList of Customers
     * @return A TableView representing the ObservableList in a tabular form
     */
    private TableView<Customer> createTable(ObservableList<Customer> customerList) {

        TableView<Customer> customerTable = new TableView<Customer>();
        List<TableColumn<Customer, ?>> tableColumns = new ArrayList<TableColumn<Customer, ?>>();

        TableColumn<Customer, Integer> idColumn = new TableColumn<Customer, Integer>("ID");
        idColumn.setCellValueFactory(new PropertyValueFactory<Customer, Integer>("id"));
        idColumn.prefWidthProperty().bind(customerTable.widthProperty().multiply(0.15));
        tableColumns.add(idColumn);

        TableColumn<Customer, String> fNameColumn = new TableColumn<Customer, String>("First Name");
        fNameColumn.setCellValueFactory(new PropertyValueFactory<Customer, String>("fName"));
        fNameColumn.prefWidthProperty().bind(customerTable.widthProperty().multiply(0.15));
        tableColumns.add(fNameColumn);

        TableColumn<Customer, String> lNameColumn = new TableColumn<Customer, String>("Last Name");
        lNameColumn.setCellValueFactory(new PropertyValueFactory<Customer, String>("lName"));
        lNameColumn.prefWidthProperty().bind(customerTable.widthProperty().multiply(0.15));
        tableColumns.add(lNameColumn);

        TableColumn<Customer, String> emailColumn = new TableColumn<Customer, String>("Email");
        emailColumn.setCellValueFactory(new PropertyValueFactory<Customer, String>("email"));
        emailColumn.prefWidthProperty().bind(customerTable.widthProperty().multiply(0.15));
        tableColumns.add(emailColumn);

        TableColumn<Customer, String> telColumn = new TableColumn<Customer, String>("tel");
        telColumn.setCellValueFactory(new PropertyValueFactory<Customer, String>("tel"));
        telColumn.prefWidthProperty().bind(customerTable.widthProperty().multiply(0.15));
        tableColumns.add(telColumn);

        TableColumn<Customer, String> addressColumn = new TableColumn<Customer, String>("address");
        addressColumn.setCellValueFactory(new PropertyValueFactory<Customer, String>("address"));
        addressColumn.prefWidthProperty().bind(customerTable.widthProperty().multiply(0.2495));
        tableColumns.add(addressColumn);

        customerTable.getColumns().addAll(tableColumns);
        customerTable.setItems(customerList);
        return customerTable;
    }

    /**
     * Loads the CSS stylesheet.
     */
    private void setStyles() {
        customerListScene.getStylesheets().add(controller.loadStylesheet());
    }

    /**
     * Getter method for the current Scene.
     * @return customerListScene
     */
    public Node getSceneRoot() {
        return mainPane;
    }

    /**
     * Sets the items stored in the Customer table
     * @param dbCustomers The Customers to be stored in the table
     */
    public void setCustomerTableItems(ObservableList<Customer> dbCustomers) {
        customerTable.setItems(dbCustomers);
    }

    /**
     * Gets the SelectionModel of the Customer table
     * @return The SelectionModel of the Customer table
     */
    public SelectionModel<Customer> getCustomerTableSelectionModel() {
        return customerTable.getSelectionModel();
    }

    /**
     * Gets the child Nodes of the form
     * @return A List of Nodes that are children of the form
     */
    public List<Node> getFormChildren() {
        return form.getChildren();
    }
}