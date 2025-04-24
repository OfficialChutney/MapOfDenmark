package com.mapofdenmark.Model.Elements;

import com.mapofdenmark.Model.Parsing.ProgressItem;

import java.awt.geom.Point2D;
import java.io.Serial;
import java.io.Serializable;

public class Bound implements Serializable, ProgressItem {
    @Serial
    private static final long serialVersionUID = -1732961369779901859L;
    private float minLat;
    private float minLon;
    private float maxLat;
    private float maxLon;

    public Bound() {
        minLat = Float.POSITIVE_INFINITY;
        minLon = Float.POSITIVE_INFINITY;
        maxLat = Float.NEGATIVE_INFINITY;
        maxLon = Float.NEGATIVE_INFINITY;
    }

    public float getMinLat() {
        return minLat;
    }

    public float getMinLon() {
        return minLon;
    }

    public float getMaxLat() {
        return maxLat;
    }

    public float getMaxLon() {
        return maxLon;
    }

    public void setLat(float lat) {
        this.minLat = Math.min(lat, this.minLat);
        this.maxLat = Math.max(lat, this.maxLat);
    }

    public void setLon(float lon) {
        this.minLon = Math.min(lon, this.minLon);
        this.maxLon = Math.max(lon, this.maxLon);
    }


    @Override
    public String toString() {
        return "Bound{" +
                "minLat=" + minLat +
                ", minLon=" + minLon +
                ", maxLat=" + maxLat +
                ", maxLon=" + maxLon +
                '}';
    }

    public Point2D.Float getRightTop() {
        return new Point2D.Float(maxLon, maxLat);
    }

    public Point2D.Float getRightBottom() {
        return new Point2D.Float(maxLon, minLat);
    }

    public Point2D.Float getLeftTop() {
        return new Point2D.Float(minLon, maxLat);

    }

    public Point2D.Float getLeftBottom() {
        return new Point2D.Float(minLon, minLat);
    }

    @Override
    public String informationText() {
        return "Creating Bound Max Lon: " + maxLon/-0.56 + ", Max Lat: " + -maxLat + ", Min Lon: " + minLon/-0.56 + " Min Lat: " + -minLat;
    }
}
