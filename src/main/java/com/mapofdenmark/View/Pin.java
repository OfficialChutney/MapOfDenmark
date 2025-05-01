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
    private Point2D.Float geoLocation;

    /**
     * Constructs a new pin with the given properties.
     *
     * @param location geographic location of the pin
     */
    public Pin(Point2D.Float location) {
        this.pinColor = MapUtil.randomColor();
        this.geoLocation = location;
        System.out.println(location);
    }

    public Pin(Point2D.Float location, Color color) {
        this.pinColor = color;
        this.geoLocation = location;
        System.out.println(location);
    }

    /**
     * Draws the pin on the map, scaling its size based on the current zoom level.
     */
    public void drawPin(GraphicsContext gc, Point2D.Float base, double zoomFactor) {
        float x = base.x;
        float y = base.y;

        // Dynamic scaling based on zoom
        float baseRadius = 6;
        float baseLineWidth = 2.5f;

        double radius = baseRadius / zoomFactor;
        if (radius > 14) radius = 14;

        double lineWidth = baseLineWidth / zoomFactor;
        if (lineWidth > 6) lineWidth = 6;

        double stemHeight = radius * 4;
        double centerY = y - stemHeight - radius;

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
    public void drawFlag(GraphicsContext gc, Point2D.Float base, double zoomFactor) {
        float x = base.x;
        float y = base.y;

        // Dynamic scaling based on zoom
        float baseStemHeight = 24;
        float baseLineWidth = 2.5f;

        double stemHeight = baseStemHeight / zoomFactor;
        if (stemHeight > 56) stemHeight = 56;

        double lineWidth = baseLineWidth / zoomFactor;
        if (lineWidth > 6) lineWidth = 6;

        double flagWidth = 16 / zoomFactor;
        double flagHeight = 10 / zoomFactor;
        if (flagWidth > 32) flagWidth = 32;
        if (flagHeight > 20) flagHeight = 20;

        double topY = y - stemHeight;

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

    public Point2D.Float getGeoLocation() {
        return geoLocation;
    }
}
