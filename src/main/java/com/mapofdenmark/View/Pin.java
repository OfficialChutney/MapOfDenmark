package com.mapofdenmark.View;

import com.mapofdenmark.Model.ADT.StringDictionary;
import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Utility.MapUtil;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import java.awt.geom.Point2D;

/**
 * Represents a pin on the Map of Denmark.
 * Each pin has a geographic location and is drawn with a specific color.
 */
public class Pin extends Point2D.Float {

    /** The color used to draw this pin. */
    private Color pinColor;

    private byte[] name;


    /** Geographic location of the pin (longitude, latitude). */

    /**
     * Constructs a new pin with the given properties.
     *
     * @param location geographic location of the pin
     */
    public Pin(Point2D.Float location, String name) {
        this.pinColor = MapUtil.randomColor();
        this.x = location.x;
        this.y = location.y;
        this.name = StringDictionary.getByteChar(name);
        System.out.println(location);
    }

    public Pin(Point2D.Float location, Color color, String name) {
        this.pinColor = color;
        this.x = location.x;
        this.y = location.y;
        this.name = StringDictionary.getByteChar(name);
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

    /**
     * Draws the flag on the map, scaling its size based on the current zoom level.
     */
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

    public String getName() {
        return StringDictionary.capitalize(StringDictionary.getString(name));
    }

    public Bound getBound() {
        return new Bound(x - 0.01f, y - 0.01f, x + 0.01f, y + 0.01f);

    }
}
