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
        float baseRadius = 5;
        float zoomFactor = (float)(1.0 / mapView.getTotalZoomFactor());
        float scaledRadius = baseRadius * zoomFactor;
        float radius;

        if (scaledRadius < 3) {
            radius = 3;
        } else if (scaledRadius > 12) {
            radius = 12;
        } else {
            radius = scaledRadius;
        }        float stemHeight = 20 * zoomFactor;

        float centerY = y - stemHeight - radius;

        // Cirkel
        Color originalFill = (Color) gc.getFill();
        gc.setFill(pinColor);
        gc.setStroke(Color.BLACK);
        gc.setLineWidth(2);
        gc.fillOval(x - radius, centerY - radius, radius * 2, radius * 2);
        gc.strokeOval(x - radius, centerY - radius, radius * 2, radius * 2);
        gc.setFill(originalFill);

        // Linje
        gc.setStroke(Color.BLACK);
        gc.setLineWidth(4);
        gc.strokeLine(x, y, x, centerY + radius);
    }

    public Color getPinColor() {
        return pinColor;
    }
}
