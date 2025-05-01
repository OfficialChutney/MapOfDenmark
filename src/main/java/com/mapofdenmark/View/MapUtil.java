package com.mapofdenmark.View;

import com.mapofdenmark.Model.DistanceUtil;
import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.View.Controllers.UIController;
import javafx.scene.canvas.Canvas;
import javafx.scene.paint.Color;
import javafx.scene.transform.Affine;
import javafx.scene.transform.NonInvertibleTransformException;
import java.awt.geom.Point2D;
import java.util.Random;


public class MapUtil {
    private static final Random rand = new Random();

    /**
     * Converts canvas coordinates to geographic coordinates (longitude, latitude).
     *
     * @param canvasX x-coordinate on the canvas
     * @param canvasY y-coordinate on the canvas
     * @return a Point2D.Float containing (longitude, latitude)
     */
    public static Point2D.Float canvasToLatLon(double canvasX, double canvasY, Bound mapBound, Canvas mapCanvas, Affine trans) {
        try {
            javafx.geometry.Point2D base = trans.inverseTransform(canvasX, canvasY);
            double w = mapCanvas.getWidth();
            double h = mapCanvas.getHeight();
            double scaleX = w / (mapBound.getMaxLon() - mapBound.getMinLon());
            double scaleY = h / (mapBound.getMaxLat() - mapBound.getMinLat());
            double scale = Math.min(scaleX, scaleY);
            double offsetX = (w - (mapBound.getMaxLon() - mapBound.getMinLon()) * scale) / 2;
            double offsetY = (h - (mapBound.getMaxLat() - mapBound.getMinLat()) * scale) / 2;
            float lon = (float) (mapBound.getMaxLon() - (base.getX() - offsetX) / scale);
            float lat = (float) (mapBound.getMinLat() + (base.getY() - offsetY) / scale);
            return new Point2D.Float(lon, lat);
        } catch (NonInvertibleTransformException e) {
            System.err.println("Transform failed: " + e.getMessage());
            return new Point2D.Float();
        }
    }

    /**
     * Converts geographic coordinates to canvas positions.
     *
     * @param geoPoint geographic point (longitude, latitude)
     * @return canvas coordinates
     */
    public static Point2D.Float geoLocationToCanvas(Point2D.Float geoPoint, Bound mapBound, Canvas mapCanvas) {
        double w = mapCanvas.getWidth();
        double h = mapCanvas.getHeight();
        double scaleX = w / (mapBound.getMaxLon() - mapBound.getMinLon());
        double scaleY = h / (mapBound.getMaxLat() - mapBound.getMinLat());
        double scale = Math.min(scaleX, scaleY);
        double offsetX = (w - (mapBound.getMaxLon() - mapBound.getMinLon()) * scale) / 2;
        double offsetY = (h - (mapBound.getMaxLat() - mapBound.getMinLat()) * scale) / 2;
        float x = (float) (offsetX + (mapBound.getMaxLon() - geoPoint.x) * scale);
        float y = (float) (offsetY + (geoPoint.y - mapBound.getMinLat()) * scale);
        return new Point2D.Float(x, y);
    }

    public static double getPixelsPerMeter(Bound currentBound, Canvas mapCanvas) {

        double widthMeters = DistanceUtil.distance(
                currentBound.getMinLat(), currentBound.getMinLon(),
                currentBound.getMinLat(), currentBound.getMaxLon()
        );

        // Calculate pixels per meter
        return mapCanvas.getWidth() / (widthMeters * 1000);
    }

    /**
     * Generates a random JavaFX color for pins.
     *
     * @return a new Color instance
     */
    public static Color randomColor() {
        return Color.rgb(rand.nextInt(256), rand.nextInt(256), rand.nextInt(256));
    }


}
