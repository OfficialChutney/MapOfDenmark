package com.mapofdenmark.Model.ADT;

public class DistanceUtils {



    public static double distance(double lat1, double lon1, double lat2, double lon2) {
        double r = 6371; // Radius of the earth in km
        double p = Math.PI / 180; // Conversion factor from degrees to radians

        double a = 0.5 - Math.cos((lat2 - lat1) * p) / 2
                + Math.cos(lat1 * p) * Math.cos(lat2 * p) *
                (1 - Math.cos((lon2 - lon1) * p)) / 2;
        
        return 2 * r * Math.asin(Math.sqrt(a));
    }
}