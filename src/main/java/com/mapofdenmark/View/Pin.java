package com.mapofdenmark.View;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import java.awt.geom.Point2D;

/**
 * Represents a pin on the Map of Denmark.
 * Each pin has a geographic location and is drawn with a specific color.
 */
public class Pin {

    /** The color used to draw this pin. */
    private Color pinColor;

    /** Geographic location of the pin (longitude, latitude). */
    Point2D.Float geoLocation;

    /** GraphicsContext where the pin is drawn. */
    GraphicsContext gc;

    /** Reference to the MapView for coordinate transformations. */
    MapView mapView;

    /**
     * Constructs a new pin with the given properties.
     *
     * @param pinColor the color of the pin
     * @param location geographic location of the pin
     * @param gc graphics context where the pin will be drawn
     * @param mapView the MapView instance for coordinate mapping
     */
    Pin(Color pinColor, Point2D.Float location, GraphicsContext gc, MapView mapView) {
        this.gc = gc;
        this.pinColor = pinColor;
        this.geoLocation = location;
        this.mapView = mapView;
        System.out.println(location);
    }

    /**
     * Draws the pin on the map, scaling its size based on the current zoom level.
     */
    public void drawPin() {
        Point2D.Float base = mapView.geoLocationToCanvas(geoLocation);
        float x = base.x;
        float y = base.y;

        // Dynamic scaling based on zoom
        float baseRadius = 6;
        float baseLineWidth = 2.5f;
        float zoomFactor = (float) mapView.getTotalZoomFactor();

        float radius = baseRadius / zoomFactor;
        if (radius > 14) radius = 14;

        float lineWidth = baseLineWidth / zoomFactor;
        if (lineWidth > 6) lineWidth = 6;

        float stemHeight = radius * 4;
        float centerY = y - stemHeight - radius;

        // Draw the circle
        Color originalFill = (Color) gc.getFill();
        gc.setFill(pinColor);
        gc.setStroke(Color.BLACK);
        gc.setLineWidth(lineWidth);
        gc.fillOval(x - radius, centerY - radius, radius * 2, radius * 2);
        gc.strokeOval(x - radius, centerY - radius, radius * 2, radius * 2);
        gc.setFill(originalFill);

        // Draw the stem line
        gc.setStroke(Color.BLACK);
        gc.setLineWidth(lineWidth);
        gc.strokeLine(x, y, x, y - stemHeight);
    }
    public void drawFlag() {
        Point2D.Float base = mapView.geoLocationToCanvas(geoLocation);
        float x = base.x;
        float y = base.y;

        // Dynamic scaling based on zoom
        float baseStemHeight = 24;
        float baseLineWidth = 2.5f;
        float zoomFactor = (float) mapView.getTotalZoomFactor();

        float stemHeight = baseStemHeight / zoomFactor;
        if (stemHeight > 56) stemHeight = 56;

        float lineWidth = baseLineWidth / zoomFactor;
        if (lineWidth > 6) lineWidth = 6;

        float flagWidth = 16 / zoomFactor;
        float flagHeight = 10 / zoomFactor;
        if (flagWidth > 32) flagWidth = 32;
        if (flagHeight > 20) flagHeight = 20;

        float topY = y - stemHeight;

        // Draw the stem
        gc.setStroke(Color.BLACK);
        gc.setLineWidth(lineWidth);
        gc.strokeLine(x, y, x, topY);

        // Draw the flag
        Color originalFill = (Color) gc.getFill();
        gc.setFill(pinColor); // same color as pin for consistency
        gc.fillRect(x, topY, flagWidth, flagHeight);
        gc.setStroke(Color.BLACK);
        gc.strokeRect(x, topY, flagWidth, flagHeight);
        gc.setFill(originalFill);
    }


    /**
     * Returns the color of this pin.
     *
     * @return the pin's color
     */
    public Color getPinColor() {
        return pinColor;
    }
}
