package com.mapofdenmark.View;

import com.mapofdenmark.Controller.UIControllers.LoadingController;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Manages the loading screen displayed during data parsing.
 * <p>
 * Creates and shows a non-resizable window with progress information,
 * and provides methods to start and stop the loader.
 * </p>
 */
public class Loader {

    Stage stage;
    LoadingController lc;

    /**
     * Prepares the loader stage by loading its FXML and controller.
     */
    public Loader() {
        stage = new Stage();
        initialize();
    }

    /**
     * Loads the loading screen layout and initializes the controller.
     * <p>
     * Reads the "/fxml/loading.fxml" resource, sets the application icon,
     * and applies the scene to the stage.
     * </p>
     */
    private void initialize() {
        try {
            stage.setResizable(false);
            FXMLLoader loadingLoader = new FXMLLoader((getClass().getResource("/fxml/loading.fxml")));
            Parent root = loadingLoader.load();
            lc = loadingLoader.getController();
            Scene scene = new Scene(root);
            stage.getIcons().add(new Image(getClass().getResource("/img/glorp_app_icon.png").toExternalForm()));
            stage.setScene(scene);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Displays the loading window and returns its controller.
     *
     * @return the {@link LoadingController} tied to this loader
     */
    public LoadingController start() {
        stage.show();
        return lc;
    }

    /**
     * Hides the loading window on the JavaFX Application Thread.
     */
    public void stop() {
        Platform.runLater(() -> {
        stage.close();
        });
    }
}
