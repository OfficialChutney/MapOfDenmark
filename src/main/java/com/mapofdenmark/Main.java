package com.mapofdenmark;

import com.mapofdenmark.Controller.Controller;
import com.mapofdenmark.Model.Model;

import com.mapofdenmark.View.Launcher;
import com.mapofdenmark.View.Loader;
import com.mapofdenmark.View.View;
import javafx.application.Application;
import javafx.stage.Stage;


public class Main extends Application {


    public static void main(String[] args) throws Exception {

        launch(args);

    }

    @Override
    public void start(Stage stage) throws Exception {

        Loader loader = new Loader(stage);
        loader.start();

//        Launcher launcher = new Launcher(stage);
//        launcher.start();


//        Model model = new Model();
//        View view = new View(stage, model);
//        new Controller(view);
    }
}