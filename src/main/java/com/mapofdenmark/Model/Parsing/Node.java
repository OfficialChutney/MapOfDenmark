package com.mapofdenmark.Model.Parsing;

import java.awt.geom.Point2D;
import java.io.Serial;
import java.io.Serializable;

public class Node extends Point2D.Float implements Serializable, ProgressItem {
    @Serial
    private static final long serialVersionUID =  972913266201328246L;

    private Node next;
    private long id;
    private int linkCounter;

    public Node(long id, float lon, float lat, Node next) {
        super(lon, lat);
        this.id = id;
        this.next = next;
        linkCounter = 0;
    }

    public Node(float lon, float lat) {
        super(lon, lat);
    }

    public Node getNext() {
        return next;
    }

    public long getID() {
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

    @Override
    public String informationText() {
        return "Generating Node ID: " + id + "; LON: " + String.format("%.7f", x/-0.56) + "; LAT: " + String.format("%.7f",-y);
    }
}