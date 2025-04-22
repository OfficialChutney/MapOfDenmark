package com.mapofdenmark.View;

import com.mapofdenmark.View.Controllers.LauncherController;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class Launcher {

    Stage stage;
    numseView numseView;

    public Launcher(numseView numseView) {
        this.stage = new Stage();
        this.numseView = numseView;
        initialize();
    }


    public void initialize() {
        try {
            FXMLLoader launcherLoader = new FXMLLoader((getClass().getResource("/fxml/launcher.fxml")));
            Parent root = launcherLoader.load();
            LauncherController lc = launcherLoader.getController();
            lc.setLauncher(this);
            Scene scene = new Scene(root);
            stage.setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void start() {
        stage.show();
    }

    public void stop() {
        stage.close();
    }

    public void fileChoosen(String file) {
        numseView.launcherFileChoosen(file);
    }






}
