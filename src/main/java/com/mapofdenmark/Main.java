package com.mapofdenmark;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;


public class Main extends Application {

    public static void main(String[] args) throws Exception {

        launch();

        //IntHashMap<String> test = new IntHashMap<>(16);
        //test.put(17263, "hello");
    }

    @Override
    public void start(Stage primaryStage) {
        try {
            URL fxmlUrl = getClass().getResource("/MapLayout.fxml");

            Parent root = FXMLLoader.load(fxmlUrl);
            Scene scene = new Scene(root);

            System.out.println("FXML URL: " + fxmlUrl);

            primaryStage.setScene(scene);
            primaryStage.setTitle("Map Of Denmark");
            primaryStage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}