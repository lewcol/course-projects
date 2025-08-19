package coffeestore;

import javafx.application.Application;
import javafx.stage.Stage;

import controller.SystemUIController;

/**
 * The main class for the application.
 * @author Leon Collins Lewsley
 */
public class App extends Application {
    
    /** 
     * Starts JavaFX and creates the primary stage.
     * @param primaryStage The primary stage
     */
    @Override
    public void start(Stage primaryStage) {
        primaryStage.setScene(new SystemUIController().getScene());
        primaryStage.setTitle("Coffee Shop");
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}