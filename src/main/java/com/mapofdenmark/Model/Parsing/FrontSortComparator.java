package com.mapofdenmark.Model.Parsing;

import com.mapofdenmark.Model.Elements.Way;

import java.awt.geom.Point2D;
import java.util.Comparator;

/**
 * Orders objects based on the coordinates of their starting point.
 * <p>
 * Accepts Way (uses its first node) or Point2D.Float directly. Other types
 * cause a runtime error.
 * </p>
 */
public class FrontSortComparator implements Comparator<Object> {

    /**
     * Compare two objects by X then Y of their first point.
     * <p>
     * If it's a Way, uses getFirstNode(); if a Point2D.Float, uses the point itself.
     * </p>
     *
     * @param o1 first item (Way or Point2D.Float)
     * @param o2 second item (Way or Point2D.Float)
     * @return negative if o1 comes before o2, zero if equal, positive if after
     * @throws RuntimeException if types are unsupported
     */
    @Override
    public int compare(Object o1, Object o2) {

        Point2D.Float o1Node;
        Point2D.Float o2Node;

        if(o1 instanceof Way w1) {
            o1Node = w1.getFirstNode();
        } else if(o1 instanceof Point2D.Float p1) {
            o1Node = p1;
        } else {
            throw new RuntimeException("Can only compare Way or Point2D.Float");
        }

        if(o2 instanceof Way w2) {
            o2Node = w2.getFirstNode();
        } else if(o2 instanceof Point2D.Float p2) {
            o2Node = p2;
        } else {
            throw new RuntimeException("Can only compare Way or Point2D.Float");
        }

        int xCompare = Float.compare(o1Node.x, o2Node.x);

        if(xCompare != 0) return xCompare;
        return Float.compare(o1Node.y, o2Node.y);


    }
}
