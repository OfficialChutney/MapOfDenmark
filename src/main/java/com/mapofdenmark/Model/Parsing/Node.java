package com.mapofdenmark.Model.Parsing;

import java.awt.geom.Point2D;

public class Node extends Point2D.Float {
    private Node next;
    private long id;
    private int linkCounter;
    private float lon, lat;

    public Node(long id, float lon, float lat, Node next) {
        super(lon, lat);
        this.id = id;
        this.next = next;
        linkCounter = 0;
        this.lon = lon;
        this.lat = lat;
    }

    public Node getNext() {
        return next;
    }

    public long getId() {
        return id;
    }

    public void purgeReferences() {
        if(next == null) return;
        next.purgeReferences();
        next = null;
    }

    public int getLinkCounter() {
        return linkCounter;
    }

    public void incrementCounter() {
        this.linkCounter++;
    }

    public float getLon() {
        return lon;
    }

    public float getLat() {
        return lat;
    }
}
