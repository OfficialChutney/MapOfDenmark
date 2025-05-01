package com.mapofdenmark.Model.Elements;

import java.awt.geom.Point2D;
import java.io.Serial;
import java.io.Serializable;

public class Bound implements Serializable {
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

    //Used for place
    public Bound(float minLon, float minLat, float maxLon, float maxLat) {
        this.minLon = minLon;
        this.maxLon = maxLon;
        this.maxLat = maxLat;
        this.minLat = minLat;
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

    public void setMaxLon(float v) {
        this.maxLon = Math.max(v, this.maxLon);
    }

    public void setMinLon(float v) {
        this.minLon = Math.min(v, this.minLon);
    }
}
