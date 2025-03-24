package com.mapofdenmark.Model.Parsing;

import java.awt.geom.Point2D;

public class Node extends Point2D.Float {
    private Node next;
    private long id;

    public Node(long id, float lon, float lat, Node next) {
        super(lon, lat);
        this.id = id;
        this.next = next;
    }

    public Node getNext() {
        return next;
    }

    public long getId() {
        return id;
    }

    public float getLon() {
        return x;
    }

    public float getLat() {
        return y;
    }

    public void purgeReferences() {
        if(next == null) return;
        next.purgeReferences();
        next = null;
    }
}
