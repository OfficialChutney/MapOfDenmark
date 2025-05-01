package com.mapofdenmark.View;

import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.View.Controllers.UIController;
import javafx.scene.transform.Affine;
import javafx.scene.transform.NonInvertibleTransformException;

import java.awt.geom.Point2D;

public class MapUtil {
    public static Point2D.Float canvasToLatLon(double canvasX, double canvasY, Bound mapBound, Affine trans, UIController uiController) {
        try {
            javafx.geometry.Point2D base = trans.inverseTransform(canvasX, canvasY);
            double w = uiController.getMapCanvas().getWidth();
            double h = uiController.getMapCanvas().getHeight();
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
}
