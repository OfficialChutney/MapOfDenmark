package com.mapofdenmark;

import com.mapofdenmark.View.UserInterface;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.layout.BorderPane;
import com.mapofdenmark.Model.ADT.IntHashMap;
import com.mapofdenmark.Model.Elements.ElementWrapper;
import com.mapofdenmark.Model.Elements.Node;
import com.mapofdenmark.Model.Elements.Way;
import com.mapofdenmark.Model.OSMParser;

public class Main extends Application {

    public static void main(String[] args) throws Exception {

        String filePath = "./src/main/resources/bornholm.osm";
        launch(args);
        OSMParser osm = new OSMParser();

        IntHashMap<String> test = new IntHashMap<>(16);
        test.put(17263, "hello");
    }
    @Override
    public void start(Stage stage) throws Exception {

        BorderPane root = new BorderPane();
        UserInterface ui = new UserInterface(root);
        root.setLeft(ui.getToolbar());

        Scene scene = new Scene(root, 800, 600);
        stage.setTitle("Map of Denmark");
        stage.setScene(scene);
        stage.show();
    }
}