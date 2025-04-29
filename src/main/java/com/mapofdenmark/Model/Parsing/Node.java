package com.mapofdenmark.Model.Parsing;

import com.mapofdenmark.Model.Elements.Address;

import java.awt.geom.Point2D;
import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * Represents a node in a linked sequence with geographic coordinates and an identifier.
 * <p>
 * Extends {@link Point2D.Float} to include longitude (x) and latitude (y) coordinates.
 * Each node can reference a next node, track a link counter, and purge chained references.
 * </p>
 */
public class Node extends Point2D.Float implements Serializable {
    @Serial
    private static final long serialVersionUID =  972913266201328246L;

    private Node next;
    private long id;
    private int linkCounter;

    /**
     * Constructs a Node with a given identifier and coordinates.
     *
     * @param id  unique identifier for this node
     * @param lon longitude (x-coordinate) of the node
     * @param lat latitude (y-coordinate) of the node
     */
    public Node(long id, float lon, float lat) {
        super(lon, lat);
        this.id = id;
        linkCounter = 0;
    }

    /**
     * Constructs a Node at the given coordinates without an identifier.
     *
     * @param lon longitude (x-coordinate) of the node
     * @param lat latitude (y-coordinate) of the node
     */
    public Node(float lon, float lat) {
        super(lon, lat);
    }

    public Node getNext() {
        return next;
    }

    public long getID() {
        return id;
    }

    /**
     * Recursively purges references to subsequent nodes, starting from this node.
     * <p>
     * Clears the {@code next} reference chain and allows for garbage collection,
     * optionally processing an address list (unused in this implementation).
     * </p>
     *
     * @param addresses list of {@link Address} objects (currently not used)
     */
    public void purgeReferences(List<Address> addresses) {
        if(next == null) return;
        next.purgeReferences(addresses);
        next = null;
    }

    public void setNext(Node next) {
        this.next = next;
    }

    public int getLinkCounter() {
        return linkCounter;
    }

    /**
     * Increments the link counter, tracking how many times this node is referenced.
     */
    public void incrementCounter() {
        this.linkCounter++;
    }

}