package com.mapofdenmark.View;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.awt.geom.Point2D;

/**
 * Repræsenterer en pin på vores Map of Denmark.
 * Hver pin har en geografisk placering og vises med en bestemt farve.
 */
public class Pin {

    /** Farven på pinnen. */
    private Color pinColor;

    /** Den geografiske placering af pinnen (bredde- og længdegrad). */
    Point2D.Float geoLocation;

    /** GraphicsContext som pinnen tegnes på. */
    GraphicsContext gc;

    /** MapView. */
    MapView mapView;

    /**
     * Opretter en ny pin med en given farve, placering og visningskontekst.
     *
     * @param pinColor  farven på pinnen.
     * @param location  geografisk placering af pinnen.
     * @param gc        grafisk kontekst, som pinnen tegnes på.
     * @param mapView   MapView.
     */
    Pin(Color pinColor, Point2D.Float location, GraphicsContext gc, MapView mapView) {
        this.gc = gc;
        this.pinColor = pinColor;
        this.geoLocation = location;
        this.mapView = mapView;
        System.out.println(location);
    }

    /**
     * Tegner pinnen på kortet med dynamisk skalering baseret på zoom-niveauet.
     */
    public void drawPin() {
        Point2D.Float base = mapView.geoLocationToCanvas(geoLocation);

        float x = base.x;
        float y = base.y;

        // Dynamisk skalering baseret på zoom-niveauet
        float baseRadius = 6;
        float baseLinjeBredde = 2.5f;
        float zoomFactor = (float) mapView.getTotalZoomFactor();

        float radius = baseRadius / zoomFactor;
        if (radius > 14) radius = 14;

        float linjeBredde = baseLinjeBredde / zoomFactor;
        if (linjeBredde > 6) linjeBredde = 6;

        float stemHeight = radius * 4;
        float centerY = y - stemHeight - radius;

        // Tegn cirklen
        Color originalFill = (Color) gc.getFill();
        gc.setFill(pinColor);
        gc.setStroke(Color.BLACK);
        gc.setLineWidth(linjeBredde);
        gc.fillOval(x - radius, centerY - radius, radius * 2, radius * 2);
        gc.strokeOval(x - radius, centerY - radius, radius * 2, radius * 2);
        gc.setFill(originalFill);

        // Tegn linjen (stammen)
        gc.setStroke(Color.BLACK);
        gc.setLineWidth(linjeBredde);
        gc.strokeLine(x, y, x, y - stemHeight);
    }

    /**
     * Returnerer farven på pinnen.
     *
     * @return pinColor pin'ens farve.
     */
    public Color getPinColor() {
        return pinColor;
    }
}