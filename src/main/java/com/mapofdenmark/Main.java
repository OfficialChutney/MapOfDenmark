package com.mapofdenmark;

import com.mapofdenmark.Controller.Controller;
import com.mapofdenmark.Model.KDTree.KDTree;
import com.mapofdenmark.Model.Model;
import com.mapofdenmark.Model.Parsing.ElementTypes;
import com.mapofdenmark.Model.Parsing.OSMReader;
import com.mapofdenmark.Model.Parsing.Relation;
import com.mapofdenmark.Model.Parsing.Way;
import com.mapofdenmark.View.View;
import javafx.application.Application;
import javafx.stage.Stage;
import com.mapofdenmark.Model.ADT.IntHashMap;

import java.util.ArrayList;
import java.util.EnumMap;

public class Main extends Application {

    public static EnumMap<ElementTypes, KDTree<Way>> map;


    public static void main(String[] args) throws Exception {

        String filePath = "./src/main/resources/bornholm.osm";
        OSMReader reader = new OSMReader();
        reader.loadOSM(filePath);


        launch(args);

        //IntHashMap<String> test = new IntHashMap<>(16);
        //test.put(17263, "hello");
    }
    @Override
    public void start(Stage stage) throws Exception {
        Model model = new Model();




        View view = new View(stage, model);
        new Controller(view);

    }


    public static void setMap(EnumMap<ElementTypes, KDTree<Way>> map) {
        Main.map = map;
    }
}