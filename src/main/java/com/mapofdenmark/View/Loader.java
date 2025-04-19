package com.mapofdenmark.View;

import com.mapofdenmark.View.Controllers.LauncherController;
import com.mapofdenmark.View.Controllers.LoadingController;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Loader {

    Stage stage;

    public Loader(Stage stage) {
        this.stage = stage;
    }


    public void start() {

        try {
            stage.setResizable(false);
            FXMLLoader loadingLoader = new FXMLLoader((getClass().getResource("/fxml/loading.fxml")));
            Parent root = loadingLoader.load();
            LoadingController lc = loadingLoader.getController();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
