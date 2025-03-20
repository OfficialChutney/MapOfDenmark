package com.mapofdenmark;

import com.mapofdenmark.Controller.Controller;
import com.mapofdenmark.View.UserInterface;
import com.mapofdenmark.View.View;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.transform.Affine;
import javafx.stage.Stage;
import javafx.scene.canvas.Canvas;
import javafx.scene.layout.BorderPane;
import com.mapofdenmark.Model.ADT.IntHashMap;
import com.mapofdenmark.Model.Elements.ElementWrapper;
import com.mapofdenmark.Model.Elements.Node;
import com.mapofdenmark.Model.Elements.Way;
import com.mapofdenmark.Model.OSMParser;

import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamReader;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;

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

        View view = new View(stage);
        new Controller(view);

        Canvas canvas = new Canvas(600, 600);
        GraphicsContext gc = canvas.getGraphicsContext2D();
        BorderPane root = new BorderPane(canvas);
        Scene scene = new Scene(root);
        stage.setTitle("Map of Denmark");
        stage.setScene(scene);
        stage.show();

        Affine affine = new Affine();

        gc.setTransform(new Affine());
        gc.setFill(Color.WHITE);
        gc.fillRect(0,0,canvas.getWidth(), canvas.getHeight());
        gc.transform(affine);
        gc.setLineWidth(1/Math.sqrt(affine.determinant()));
        gc.setStroke(Color.BLACK);

        String filePath = "./src/main/resources/denmark-latest.osm";
        OSMParser osm = new OSMParser();
        ElementWrapper wrapper = osm.parse(filePath);


        IntHashMap<Way> ways = wrapper.getWays();
        IntHashMap<Node> nodes = wrapper.getNodes();

        for (long id : ways.getKeySet()) {

            ways.getValue(id).draw(gc, nodes);
        }
        System.out.println("Done drawing");


        //UserInterface ui = new UserInterface(root);
        //root.setLeft(ui.getToolbar());


    }
}