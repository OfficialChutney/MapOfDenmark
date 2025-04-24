package com.mapofdenmark.View;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.awt.geom.Point2D;


public class Pin {
    private Color pinColor;
    Point2D.Float geoLocation;
    GraphicsContext gc;
    MapView mapView;

    Pin(Color pinColor, Point2D.Float location, GraphicsContext gc, MapView mapView) {
        this.gc = gc;
        this.pinColor = pinColor;
        this.geoLocation = location;
        this.mapView = mapView;
        System.out.println(location);
    }

    public void drawPin() {
        Point2D.Float base = mapView.geoLocationToCanvas(geoLocation);

        float x = base.x;
        float y = base.y;

        // Dynamisk scale
        float baseRadius = 6;
        float baseLinjeBredde = 2.5f;
        float zoomFactor = (float) mapView.getTotalZoomFactor();
        //Cirkel

        float radius = baseRadius / zoomFactor;
        if (radius > 14) radius = 14;
        //Linje

        float linjeBredde = baseLinjeBredde / zoomFactor;
        if (linjeBredde > 6) linjeBredde = 6;


        float stemHeight = radius * 4;
        float centerY = y - stemHeight - radius;

        // Cirkel
        Color originalFill = (Color) gc.getFill();
        gc.setFill(pinColor);
        gc.setStroke(Color.BLACK);
        gc.setLineWidth(linjeBredde);
        gc.fillOval(x - radius, centerY - radius, radius * 2, radius * 2);
        gc.strokeOval(x - radius, centerY - radius, radius * 2, radius * 2);
        gc.setFill(originalFill);

        // Linje
        gc.setStroke(Color.BLACK);
        gc.setLineWidth(linjeBredde);
        gc.strokeLine(x, y, x, y - stemHeight);
    }

    public Color getPinColor() {
        return pinColor;
    }
}
