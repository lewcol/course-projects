package view;

import controller.SystemUIController;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class SystemUIView {
    private SystemUIController controller;
    private Scene systemUIScene;
    private TabPane mainMenu;
    private VBox errorBox;
    private VBox saveBox;

    /**
     * isError is used when we only want to display an error, useful if there is an issue initialising the controllers
     */
    public SystemUIView(SystemUIController controller, boolean isError) {
        this.controller = controller;
        errorBox = createErrorScreen();
        if (isError) {
            systemUIScene = new Scene(errorBox, 1280, 960);
        }
        else {
            mainMenu = createMainMenu();
            
            saveBox = createSaveScreen();
            saveBox.setId("save-screen");
    
            systemUIScene = new Scene(mainMenu, 1280, 960);
        }
        setStyles();
    }

    private TabPane createMainMenu() {
        TabPane t = new TabPane();
        Tab customersTab = new Tab("Customers", controller.getCustomerSceneRoot());
        Tab ordersTab = new Tab("Order", controller.getOrderMenuSceneRoot());
        Tab productsTab = new Tab("Maintenance", controller.getProductSceneRoot());

        customersTab.setClosable(false);
        ordersTab.setClosable(false);
        productsTab.setClosable(false);

        t.getTabs().addAll(customersTab, ordersTab, productsTab);
        return t;
    }

    /** 
     * Create the screen that displays when an error occurs.
     * @return The root Node of the error scene
     */
    private VBox createErrorScreen() {
        VBox v = new VBox(20);
        Label heading = new Label("A fatal error has occcured. Stack trace:");
        heading.setId("error-heading");

        TextArea stackTrace = new TextArea();
        stackTrace.setEditable(false);

        Button exitButton = new Button("Quit");
        exitButton.setOnAction(_ -> System.exit(1));
        
        v.getChildren().addAll(heading, stackTrace, exitButton);
        return v;
    }

    /**
     * Create the screen that displays when the user saves and quits.
     * @return The root Node of the save scene
     */
    private VBox createSaveScreen() {
        VBox v = new VBox();
        Label savePrompt = new Label("Would you like to save?");
        savePrompt.setId("save-prompt");
        HBox saveButtons = new HBox();
        Button saveConfirmButton = new Button("Save");
        saveConfirmButton.setOnAction(_ -> controller.saveToDBAndQuit());
        Button noSaveConfirmButton = new Button("Do Not Save");
        noSaveConfirmButton.setOnAction(_ -> System.exit(0));
        saveButtons.getChildren().addAll(saveConfirmButton, noSaveConfirmButton);
        saveButtons.setSpacing(10);
        saveButtons.setId("save-buttons");
        v.getChildren().addAll(savePrompt, saveButtons);
        return v;
    }

    /**
     * Loads the CSS stylesheet.
     */
    private void setStyles() {
        systemUIScene.getStylesheets().add(controller.loadStylesheet());
    }

    /**
     * Getter method for the current Scene.
     * @return systemUIScene
     */
    public Scene getScene() {
        return systemUIScene;
    }

    /**
     * Setter method to set the root of the Scene
     * @param root The new root
     */
    public void setSystemUISceneRoot(Parent root) {
        systemUIScene.setRoot(root);
    }

    /**
     * Getter method for the save screen root
     * @return VBox which is the root for the save screen
     */
    public VBox getSaveBox() {
        return saveBox;
    }

    /**
     * Getter method for the error screen root
     * @return VBox which is the root for the error screen
     */
    public VBox getErrorBox() {
        return errorBox;
    }

    /**
     * Sets the root of the Scene
     * @param root The root of the Scene
     */
    public void setSceneRoot(VBox root) {
        systemUIScene.setRoot(root);
    }
}
