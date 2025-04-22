package com.mapofdenmark.Controller;

import com.mapofdenmark.Model.Model;
import com.mapofdenmark.View.View;
import com.mapofdenmark.View.numseView;
import javafx.geometry.Point2D;


public class Controller {
    private double lastX;
    private double lastY;
    private numseView numseView;
    private Model model;

    public Controller() {
        model = new Model(this);
        numseView = new numseView(this);
    }


    private void initializeProgram() {
        View mapview = numseView.startMapApplication();
        initializePan(mapview);
        initializeZoom(mapview);

    }

    private void initializePan(View view) {
        view.getMapCanvas().setOnMousePressed(e -> {
            lastX = e.getX();
            lastY = e.getY();
            System.out.println(view.canvasToLatLon(lastX, lastY));
        });

        view.getMapCanvas().setOnMouseDragged(e -> {
            double dx = e.getX() - lastX;
            double dy = e.getY() - lastY;

            if (e.isPrimaryButtonDown()) {
                view.pan(dx, dy);
            }
            lastX = e.getX();
            lastY = e.getY();
        });
    }

    private void initializeZoom(View view) {
        view.getMapCanvas().setOnScroll(e -> {
            double zoomFactor = (e.getDeltaY() > 0) ? 1.1 : 0.9;
            Point2D sceneCoords = view.getMapCanvas().localToScene(e.getX(), e.getY());
            view.zoom(zoomFactor, sceneCoords.getX(), sceneCoords.getY());
        });
    }

    public void startParsing(String file) {
        model.startParsing(numseView.startLoader(), file);
    }

    public void parsingDone() {
        numseView.stopLoader();
        initializeProgram();
    }

    public void start() {
        numseView.startLauncher();
    }

    public Model getModel() {
        return model;
    }
}
