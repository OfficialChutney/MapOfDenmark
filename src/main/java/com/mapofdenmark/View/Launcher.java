package com.mapofdenmark.View;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Launcher {

    Stage stage;

    public Launcher(Stage stage) {
        this.stage = stage;
    }


    public void start() {

        try {
            Parent root = FXMLLoader.load(getClass().getResource("/fxml/launcher.fxml"));
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }






}
