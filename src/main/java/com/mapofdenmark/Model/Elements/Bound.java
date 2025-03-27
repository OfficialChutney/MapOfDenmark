package com.mapofdenmark.Model.Elements;

public class Bound {

    private static double minLat = 0;
    private static double minLon = 0;
    private static double maxLat = 0;
    private static double maxLon = 0;

    public static void setMinLat(double minLat) {
        Bound.minLat = minLat;
    }

    public static void setMinLon(double minLon) {
        Bound.minLon = minLon;
    }

    public static void setMaxLat(double maxLat) {
        Bound.maxLat = maxLat;
    }

    public static void setMaxLon(double maxLon) {
        Bound.maxLon = maxLon;
    }


    public static double getMinLat() {
        return minLat;
    }

    public static double getMinLon() {
        return minLon;
    }

    public static double getMaxLat() {
        return maxLat;
    }

    public static double getMaxLon() {
        return maxLon;
    }
}
