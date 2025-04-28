package com.mapofdenmark.Model.Parsing;

import com.mapofdenmark.Model.Elements.Address;

import java.awt.geom.Point2D;
import java.io.Serial;
import java.io.Serializable;
import java.util.List;

public class Node extends Point2D.Float implements Serializable {
    @Serial
    private static final long serialVersionUID =  972913266201328246L;

    private Node next;
    private long id;
    private int linkCounter;

    public Node(long id, float lon, float lat) {
        super(lon, lat);
        this.id = id;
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

    public void purgeReferences(List<Address> addreses) {
        if(next == null) return;
        next.purgeReferences(addreses);
        next = null;
    }

    public void setNext(Node next) {
        this.next = next;
    }

    public int getLinkCounter() {
        return linkCounter;
    }

    public void incrementCounter() {
        this.linkCounter++;
    }

}