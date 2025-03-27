package com.mapofdenmark.Model.Elements;

public class Bound {

    private double minLat;
    private double minLon;
    private double maxLat;
    private double maxLon;

    public Bound(double minLat, double minLon, double maxLat, double maxLon) {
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

    public double getMinLat() {
        return minLat;
    }

    public double getMinLon() {
        return minLon;
    }

    public double getMaxLat() {
        return maxLat;
    }

    public double getMaxLon() {
        return maxLon;
    }

    public void setMinLat(double minLat) {
        this.minLat = minLat;
    }

    public void setMinLon(double minLon) {
        this.minLon = minLon;
    }

    public void setMaxLat(double maxLat) {
        this.maxLat = maxLat;
    }

    public void setMaxLon(double maxLon) {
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
}
