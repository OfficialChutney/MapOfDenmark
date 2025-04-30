package com.mapofdenmark.View;

import com.mapofdenmark.View.Controllers.LauncherController;
import com.mapofdenmark.View.Controllers.LoadingController;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.io.IOException;

public class Loader {

    Stage stage;
    LoadingController lc;

    public Loader() {
        stage = new Stage();
        initialize();
    }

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


    public LoadingController start() {
        stage.show();
        return lc;
    }

    public void stop() {
        Platform.runLater(() -> {
        stage.close();
        });
    }
}
