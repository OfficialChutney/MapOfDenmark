package com.mapofdenmark;

import com.mapofdenmark.Controller.Controller;
import com.mapofdenmark.Model.DistanceUtil;
import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.KDTree.KDItem;
import com.mapofdenmark.Model.KDTree.KDNode;
import com.mapofdenmark.Model.KDTree.KDTree;
import com.mapofdenmark.Model.Model;

import com.mapofdenmark.View.View;
import javafx.application.Application;
import javafx.stage.Stage;


public class Main extends Application {


    public static void main(String[] args) throws Exception {

        launch(args);

    }

    @Override
    public void start(Stage stage) throws Exception {
        Model model = new Model();
        View view = new View(stage, model);
        new Controller(view);
    }
}