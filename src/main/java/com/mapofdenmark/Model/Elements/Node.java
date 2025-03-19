package com.mapofdenmark.Model.Elements;

import java.util.HashMap;

public class Node extends Element {

    private Restriction restriction;
    private final double lat;
    private final double lon;
    private int linkCounter;

    public Node(long id, HashMap<String, String> tags, double lat, double lon) {
        super(id, tags);
        this.lon = lon;
        this.lat = lat;
        linkCounter = 0;
        restriction = null;
    }


    public double getLat() {
        return lat;
    }

    public double getLon() {
        return lon;
    }

    public void incrementLinkCount() {
        linkCounter++;
    }

    public int getLinkCounter() {
        return linkCounter;
    }

    public Restriction getRestriction() {
        return restriction;
    }

    public void setRestriction(Restriction restriction) {
        this.restriction = restriction;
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
