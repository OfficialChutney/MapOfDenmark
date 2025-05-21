package com.mapofdenmark.View;

import com.mapofdenmark.Model.ADT.StringDictionary;
import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Utility.MapUtil;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import java.awt.geom.Point2D;

/**
 * A visual marker placed on the map at a given longitude and latitude.
 * <p>
 * The pin adjusts its radius and stroke width dynamically according to the
 * current zoom level using the scaling law:
 * <pre>radius = baseRadius / zoomFactor,</pre>
 * with an upper cap to preserve visibility at low zoom. Similar logic applies
 * to the flag dimensions, based on <code>stemHeight</code> and <code>flagWidth</code>.
 * </p>
 */
public class Pin extends Point2D.Float {

    private Color pinColor;
    private byte[] name;


    /**
     * Create a new pin with a random color.
     *
     * @param location geographic coordinates (lon, lat)
     * @param name     text label for this pin
     */
    public Pin(Point2D.Float location, String name) {
        this.pinColor = MapUtil.randomColor();
        this.x = location.x;
        this.y = location.y;
        this.name = StringDictionary.getByteChar(name);
        System.out.println(location);
    }

    /**
     * Create a new pin with a specified color.
     *
     * @param location geographic coordinates (lon, lat)
     * @param color    fill color for pin and flag
     * @param name     text label for this pin
     */
    public Pin(Point2D.Float location, Color color, String name) {
        this.pinColor = color;
        this.x = location.x;
        this.y = location.y;
        this.name = StringDictionary.getByteChar(name);
    }

    /**
     * Draws the pin head (circle) and stem on the canvas.
     * <p>
     * Uses:
     * <pre>radius = baseRadius / zoomFactor</pre>
     * and
     * <pre>lineWidth = baseLineWidth / zoomFactor</pre>
     * capped at <code>maxRadius</code> and <code>maxLineWidth</code>.
     * </p>
     *
     * @param gc         the graphics context to draw on
     * @param base       canvas position corresponding to this pin
     * @param zoomFactor current zoom multiplier (higher means closer in)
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
     * Draws a flag marker instead of a circle, with dynamic sizing:
     * <pre>flagWidth = baseFlagW / zoomFactor</pre>
     * and <pre>stemHeight = baseStemH / zoomFactor</pre>,
     * each clamped to a maximum.
     *
     * @param gc         graphics context for rendering
     * @param base       canvas position for the flag pole base
     * @param zoomFactor zoom multiplier defining scale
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

    /**
     * @return the pin's label, turned back into a human-readable string
     */
    public String getName() {
        return StringDictionary.capitalize(StringDictionary.getString(name));
    }
    /**
     * Provides a small geographic bounding box around this pin:
     * +-0.01° in both latitude and longitude.
     *
     * @return a Bound approximating this pin's location.
     */
    public Bound getBound() {
        return new Bound(x - 0.01f, y - 0.01f, x + 0.01f, y + 0.01f);

    }
}
