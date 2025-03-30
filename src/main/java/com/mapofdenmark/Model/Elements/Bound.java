package com.mapofdenmark.Model.Elements;

import java.awt.geom.Point2D;

public class Bound {

    private float minLat;
    private float minLon;
    private float maxLat;
    private float maxLon;

    public Bound(float minLat, float minLon, float maxLat, float maxLon) {
        this.minLat = minLat;
        this.minLon = minLon;
        this.maxLat = maxLat;
        this.maxLon = maxLon;
    }

    public Bound() {
        minLat = Float.MAX_VALUE;
        minLon = Float.MAX_VALUE;
        maxLat = Float.MIN_VALUE;
        maxLon = Float.MIN_VALUE;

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

    public void setMinLat(float minLat) {
        this.minLat = minLat;
    }

    public void setMinLon(float minLon) {
        this.minLon = minLon;
    }

    public void setMaxLat(float maxLat) {
        this.maxLat = maxLat;
    }

    public void setMaxLon(float maxLon) {
        this.maxLon = maxLon;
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
}
