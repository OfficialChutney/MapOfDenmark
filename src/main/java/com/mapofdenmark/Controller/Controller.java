package com.mapofdenmark.Controller;

import com.mapofdenmark.Model.Model;
import com.mapofdenmark.View.MapView;
import com.mapofdenmark.View.View;
import javafx.geometry.Point2D;


public class Controller {
    private double lastX;
    private double lastY;
    private View View;
    private Model model;
    private static boolean objectFileDone = false;

    public Controller() {
        model = new Model(this);
        View = new View(this);
    }


    private void initializeProgram(String name) {
        MapView mapview = View.startMapApplication(name);
        initializePan(mapview);
        initializeZoom(mapview);

    }

    private void initializePan(MapView mapView) {
        mapView.getMapCanvas().setOnMousePressed(e -> {
            lastX = e.getX();
            lastY = e.getY();
        });

        mapView.getMapCanvas().setOnMouseDragged(e -> {
            double dx = e.getX() - lastX;
            double dy = e.getY() - lastY;

            if (e.isPrimaryButtonDown()) {
                mapView.pan(dx, dy);
            }
            lastX = e.getX();
            lastY = e.getY();
        });
    }

    private void initializeZoom(MapView mapView) {
        mapView.getMapCanvas().setOnScroll(e -> {
            double zoomFactor = (e.getDeltaY() > 0) ? 1.05 : 0.95;
            Point2D sceneCoords = mapView.getMapCanvas().localToScene(e.getX(), e.getY());
            mapView.zoom(zoomFactor, sceneCoords.getX(), sceneCoords.getY());
        });
    }

    public void startParsing(String file) {
        model.startParsing(view.startLoader(), file);
    }

    public void parsingDone(String name) {
        View.stopLoader();
        initializeProgram(name);
    }

    public void start() {
        View.startLauncher();
    }

    public Model getModel() {
        return model;
    }

    public static boolean isObjectFileDone() {
        return objectFileDone;
    }

    public static void setObjectFileDone(boolean objectFileDone) {
        Controller.objectFileDone = objectFileDone;
    }

    public UIController getUiController(){
        return uiController;
    }
}
