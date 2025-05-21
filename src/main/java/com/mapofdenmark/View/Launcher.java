package com.mapofdenmark.View;

import com.mapofdenmark.Controller.UIControllers.LauncherController;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Handles the opening screen of the application, allowing the user to
 * choose a map file and launch the main view.
 */
public class Launcher {

    Stage stage;
    View View;

    /**
     * Creates a new launcher tied to the main view.
     * @param View the main application view
     */
    public Launcher(View View) {
        this.stage = new Stage();
        this.View = View;
        initialize();
    }

    /**
     * Sets up the launcher window from its FXML definition.
     * Loads the layout, controller, icon, and title. Logs any IO errors.
     */
    public void initialize() {
        try {
            FXMLLoader launcherLoader = new FXMLLoader((getClass().getResource("/fxml/launcher.fxml")));
            Parent root = launcherLoader.load();
            LauncherController lc = launcherLoader.getController();
            lc.setLauncher(this);
            Scene scene = new Scene(root);
            //application icon
            stage.getIcons().add(new Image(getClass().getResource("/img/glorp_app_icon.png").toExternalForm()));
            stage.setTitle("Glorp Map");
            stage.setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Shows the launcher window.
     */
    public void start() {
        stage.show();
    }

    /**
     * Closes the launcher window.
     */
    public void stop() {
        stage.close();
    }

    /**
     * Notifies the main view that a file has been selected.
     * @param file the path to the chosen file
     */
    public void fileChoosen(String file) {
        View.launcherFileChoosen(file);
    }






}
