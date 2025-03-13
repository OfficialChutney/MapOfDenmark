package com.mapofdenmark;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.layout.BorderPane;

import java.io.*;
import java.nio.file.Files;
import java.util.Map;

public class Main extends Application {

    public static void main(String[] args) throws IOException {
        File pbfFile = new File("src/main/resources/denmark-latest.osm.pbf");

        System.out.println(pbfFile.hashCode());

        final long A = 2654435761L;
        int key = 18473605;
        long hash = (key * A) & 0xFFFFFFFFL;
        long index = (int) (hash % 32);

        System.out.println(index);
        launch(args);
    }

    @Override
    public void start(Stage stage) throws Exception {
        UserInterface ui = new UserInterface();

        BorderPane root = new BorderPane();
        root.setLeft(ui.getToolbar());

        Scene scene = new Scene(root, 800, 600);
        stage.setTitle("Map of Denmark");
        stage.setScene(scene);
        stage.show();
    }
}