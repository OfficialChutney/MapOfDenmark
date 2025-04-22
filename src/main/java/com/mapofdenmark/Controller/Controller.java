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

    public Controller() {
        model = new Model(this);
        View = new View(this);
    }


    private void initializeProgram() {
        MapView mapview = View.startMapApplication();
        initializePan(mapview);
        initializeZoom(mapview);

    }

    private void initializePan(MapView mapView) {
        mapView.getMapCanvas().setOnMousePressed(e -> {
            lastX = e.getX();
            lastY = e.getY();
            System.out.println(mapView.canvasToLatLon(lastX, lastY));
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
            double zoomFactor = (e.getDeltaY() > 0) ? 1.1 : 0.9;
            Point2D sceneCoords = mapView.getMapCanvas().localToScene(e.getX(), e.getY());
            mapView.zoom(zoomFactor, sceneCoords.getX(), sceneCoords.getY());
        });
    }

    public void startParsing(String file) {
        model.startParsing(View.startLoader(), file);
    }

    public void parsingDone() {
        View.stopLoader();
        initializeProgram();
    }

    public void start() {
        View.startLauncher();
    }

    public Model getModel() {
        return model;
    }
}
