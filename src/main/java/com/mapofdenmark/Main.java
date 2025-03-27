package com.mapofdenmark;

import com.mapofdenmark.Controller.Controller;
import com.mapofdenmark.Model.Model;
import com.mapofdenmark.View.View;
import javafx.application.Application;
import javafx.stage.Stage;
import com.mapofdenmark.Model.ADT.IntHashMap;

public class Main extends Application {

    public static void main(String[] args) throws Exception {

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
}