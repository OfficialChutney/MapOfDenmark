package com.mapofdenmark.Controller;

import com.mapofdenmark.View.View;
import javafx.geometry.Point2D;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;


public class Controller {
    double lastX;
    double lastY;

    public Controller(View view) {
        view.canvas.setOnMousePressed(e -> {
            lastX = e.getX();
            lastY = e.getY();
            System.out.println(view.canvasToLatLon(lastX, lastY));
        });

        view.canvas.setOnMouseDragged(e -> {
            double dx = e.getX() - lastX;
            double dy = e.getY() - lastY;

            if (e.isPrimaryButtonDown()) {
                view.pan(dx, dy);
            }
            lastX = e.getX();
            lastY = e.getY();
        });

        view.canvas.setOnScroll(e -> {
            double zoomFactor = (e.getDeltaY() > 0) ? 1.1 : 0.9;
            Point2D sceneCoords = view.canvas.localToScene(e.getX(), e.getY());
            view.zoom(zoomFactor, sceneCoords.getX(), sceneCoords.getY());
        });

    }
}
