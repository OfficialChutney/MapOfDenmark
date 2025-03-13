package com.mapofdenmark.Model.Elements;

import java.util.HashMap;
import java.util.Map;

public class Node extends Element {

    private final double lat;
    private final double lon;

    public Node(long id, HashMap<String, String> tags, double lat, double lon) {
        super(id, tags);
        this.lon = lon;
        this.lat = lat;

    }


    public double getLat() {
        return lat;
    }

    public double getLon() {
        return lon;
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder();
        builder.append("NODE").append("\n");
        builder.append("Latitude: ").append(lat).append("\n");;
        builder.append("Longitude: ").append(lon).append("\n");
        builder.append(super.toString());

        return builder.toString();

    }
}
