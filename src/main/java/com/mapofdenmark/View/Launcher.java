package com.mapofdenmark.View;

import com.mapofdenmark.Controller.UIControllers.LauncherController;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.io.IOException;

public class Launcher {

    Stage stage;
    View View;

    public Launcher(View View) {
        this.stage = new Stage();
        this.View = View;
        initialize();
    }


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

    public void start() {
        stage.show();
    }

    public void stop() {
        stage.close();
    }

    public void fileChoosen(String file) {
        View.launcherFileChoosen(file);
    }






}
