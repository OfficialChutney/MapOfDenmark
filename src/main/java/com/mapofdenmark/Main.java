package com.mapofdenmark;

import com.mapofdenmark.Controller.Controller;

import javafx.application.Application;
import javafx.stage.Stage;


public class Main extends Application {


    public static void main(String[] args) throws Exception {

        launch(args);

    }

    @Override
    public void start(Stage stage) throws Exception {

        Controller controller = new Controller();
        controller.start();

    }
}