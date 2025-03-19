package com.mapofdenmark;

import com.mapofdenmark.View.UserInterface;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.layout.BorderPane;

public class Main extends Application {

    public static void main(String[] args) throws Exception {

        launch(args);
    }

    @Override
    public void start(Stage stage) throws Exception {
        BorderPane root = new BorderPane();

        UserInterface ui = new UserInterface(root);

        Scene scene = new Scene(root, 800, 600);
        stage.setTitle("Map of Denmark");
        stage.setScene(scene);
        stage.show();
    }
}