package com.mapofdenmark.Controller;

import com.mapofdenmark.View.View;
import javafx.geometry.Point2D;


public class Controller {
    double lastX;
    double lastY;

    public Controller(View view){
        view.canvas.setOnMousePressed(e -> {
            lastX = e.getX();
            lastY = e.getY();
        });

        view.canvas.setOnMouseDragged(e -> {
            if (e.isPrimaryButtonDown()) {
                Point2D lastmodel = view.mousetoModel(lastX, lastY);
                Point2D newmodel = view.mousetoModel(e.getX(), e.getY());
                //model.add(lastmodel, newmodel);

                view.redraw();
            } else {
                double dx = e.getX() - lastX;
                double dy = e.getY() - lastY;
                view.pan(dx, dy);
            }
            lastX = e.getX();
            lastY = e.getY();
        });


    }
}
