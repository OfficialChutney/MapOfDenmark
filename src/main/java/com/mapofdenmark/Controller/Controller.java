package com.mapofdenmark.Controller;

import com.mapofdenmark.Model.Model;
import com.mapofdenmark.Model.Parsing.OSMReader;
import com.mapofdenmark.View.MapView;
import com.mapofdenmark.View.View;
import javafx.geometry.Point2D;
import javafx.scene.canvas.Canvas;


public class Controller {
    private double lastX;
    private double lastY;
    private View view;
    private Model model;

    public Controller() {
        view = new View(this);
        model = new Model(this);
    }


    private void initializeProgram() {
        MapView mapview = view.startMapApplication();
        initializePan(mapview);
        initializeZoom(mapview);
    }

    private void initializePan(MapView mapView) {
        mapView.getCanvas().setOnMousePressed(e -> {
            lastX = e.getX();
            lastY = e.getY();
            System.out.println(mapView.canvasToLatLon(lastX, lastY));
        });

        mapView.getCanvas().setOnMouseDragged(e -> {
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
        mapView.getCanvas().setOnScroll(e -> {
            double zoomFactor = (e.getDeltaY() > 0) ? 1.1 : 0.9;
            Point2D sceneCoords = mapView.getCanvas().localToScene(e.getX(), e.getY());
            mapView.zoom(zoomFactor, sceneCoords.getX(), sceneCoords.getY());
        });
    }

    public void startParsing(String file) {
        OSMReader reader = new OSMReader(view.startLoader(), file, model);
        reader.start();
    }

    public void parsingDone() {
        view.stopLoader();
        initializeProgram();
    }

    public void start() {
        view.startLauncher();
    }

    public Model getModel() {
        return model;
    }
}
