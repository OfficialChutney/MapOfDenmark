package com.mapofdenmark.Model.Elements;

import java.awt.geom.Point2D;
import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * A node in a linked sequence that carries geographic coordinates and an identifier.
 * <p>
 * Built on top of {@link Point2D.Float}, it stores longitude (x) and latitude (y).
 * Each node can link to another node, keep track of how often it’s referenced,
 * and clear its chain of links to allow for garbage collection.
 * </p>
 */
public class Node extends Point2D.Float implements Serializable {
    @Serial
    private static final long serialVersionUID =  972913266201328246L;

    private Node next;
    private long id;
    private int linkCounter;

    /**
     * Create a node with a specific identifier and location.
     *
     * @param id  unique ID for this node
     * @param lon longitude (x-coordinate)
     * @param lat latitude (y-coordinate)
     */
    public Node(long id, float lon, float lat) {
        super(lon, lat);
        this.id = id;
        linkCounter = 0;
    }

    /**
     * Create a node at the given coordinates without assigning an ID.
     *
     * @param lon longitude (x-coordinate)
     * @param lat latitude (y-coordinate)
     */
    public Node(float lon, float lat) {
        super(lon, lat);
    }

    /**
     * Get the next node in the sequence.
     *
     * @return the linked node, or null if none is set
     */
    public Node getNext() {
        return next;
    }

    /**
     * Retrieve this node's identifier.
     *
     * @return the unique ID of the node
     */
    public long getID() {
        return id;
    }

    /**
     * Recursively clears references from this node onward.
     * <p>
     * Walks the chain of {@code next} links, nulling each one so
     * that the entire sequence can be garbage-collected.
     * The {@code addresses} list is provided for compatibility but not used.
     * </p>
     *
     * @param addresses list of Address objects (ignored in this implementation)
     */
    public void purgeReferences(List<Address> addresses) {
        if(next == null) return;
        next.purgeReferences(addresses);
        next = null;
    }

    /**
     * Link this node to another.
     *
     * @param next the node to attach as the successor
     */
    public void setNext(Node next) {
        this.next = next;
    }

    /**
     * How many times this node has been referenced.
     *
     * @return the current link count
     */
    public int getLinkCounter() {
        return linkCounter;
    }

    /**
     * Increase the reference counter by one.
     * <p>
     * Call this each time another object links to this node.
     * </p>
     */
    public void incrementCounter() {
        this.linkCounter++;
    }

}