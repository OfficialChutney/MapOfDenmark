package com.mapofdenmark.Utility;

import com.mapofdenmark.Model.Elements.Bound;
import javafx.scene.canvas.Canvas;
import javafx.scene.paint.Color;
import javafx.scene.transform.Affine;
import javafx.scene.transform.NonInvertibleTransformException;
import java.awt.geom.Point2D;
import java.util.Random;

/**
 * Utility methods for converting between geographic coordinates (longitude, latitude)
 * and canvas (pixel) positions, as well as computing pixel density and random colors.
 */
public class MapUtil {
    private static final Random rand = new Random();

    /**
     * Translates a point on the canvas back to geographic coordinates.
     *<p>
     * It applies the inverse Affine transform to get normalized coordinates,
     * then uses a linear mapping (scale and offset) to fit the current map bounds.
     * See:
     * <a href="https://en.wikipedia.org/wiki/Affine_transformation">Affine transform (Wikipedia)</a>
     * and
     * <a href="https://en.wikipedia.org/wiki/Linear_interpolation">Linear interpolation</a>.
     *</p>
     *
     * @param canvasX   pixel X on the canvas
     * @param canvasY   pixel Y on the canvas
     * @param mapBound  geographic bounding box of the map (min/max lon/lat)
     * @param mapCanvas the Canvas displaying the map
     * @param trans     Affine transform applied to the canvas
     * @return a Point2D.Float with longitude (x) and latitude (y)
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
     * Converts geographic coordinates (longitude, latitude) to canvas pixel positions.
     *<p>
     * Uses a uniform scale factor and centers the map within the canvas.
     * See linear interpolation concepts:
     * <a href="https://en.wikipedia.org/wiki/Linear_interpolation">Linear interpolation</a>.
     *</p>
     *
     * @param geoPoint  geographic point (lon=x, lat=y)
     * @param mapBound  geographic bounding box of the map
     * @param mapCanvas the Canvas displaying the map
     * @return a Point2D.Float with canvas X and Y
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

    /**
     * Estimates how many canvas pixels correspond to one meter on the ground,
     * based on the Haversine-derived width of the map bounds.
     *<p>
     * Uses great-circle distance: see
     * <a href="https://en.wikipedia.org/wiki/Haversine_formula">Haversine formula</a>.
     *</p>
     *
     * @param currentBound geographic box to measure width (lat constant)
     * @param mapCanvas    the Canvas displaying the map
     * @return pixels per meter
     */
    public static double getPixelsPerMeter(Bound currentBound, Canvas mapCanvas) {

        double widthMeters = DistanceUtil.distance(
                currentBound.getMinLat(), currentBound.getMinLon(),
                currentBound.getMinLat(), currentBound.getMaxLon()
        );

        // Calculate pixels per meter
        return mapCanvas.getWidth() / (widthMeters * 1000);
    }

    /**
     * Picks a random solid color for pins.
     *
     * @return a randomly generated Color
     */
    public static Color randomColor() {
        return Color.rgb(rand.nextInt(256), rand.nextInt(256), rand.nextInt(256));
    }


}
