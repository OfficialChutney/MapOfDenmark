package com.mapofdenmark.Model.Parsing;

import com.mapofdenmark.Model.Elements.Way;

import java.awt.geom.Point2D;
import java.util.Comparator;

/**
 * Comparator that sorts objects by the coordinates of their "first node" in ascending order.
 * <p>
 * Supports objects of type {@link Way} (compares the first node of the way) and
 * {@link Point2D.Float} directly. Other types will result in a runtime exception.
 * </p>
 */
public class FrontSortComparator implements Comparator<Object> {

    /**
     * Compares two objects by their X and Y coordinates of the first node.
     * <p>
     * If the object is a {@link Way}, the comparator uses its {@code getFirstNode()}.
     * If the object is a {@link Point2D.Float}, it uses the point itself.
     * </p>
     *
     * @param o1 the first object to compare (must be a Way or Point2D.Float)
     * @param o2 the second object to compare (must be a Way or Point2D.Float)
     * @return a negative integer, zero, or a positive integer as the first argument
     *         is less than, equal to, or greater than the second by X then Y coordinates
     * @throws RuntimeException if either argument is not a {@code Way} or {@code Point2D.Float}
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
            throw new RuntimeException("Comparator only allows Point2D.Float objects or Ways!");
        }

        if(o2 instanceof Way w2) {
            o2Node = w2.getFirstNode();
        } else if(o2 instanceof Point2D.Float p2) {
            o2Node = p2;
        } else {
            throw new RuntimeException("Comparator only allows Point2D.Float objects or Ways!");
        }

        int xCompare = Float.compare(o1Node.x, o2Node.x);

        if(xCompare != 0) return xCompare;
        return Float.compare(o1Node.y, o2Node.y);


    }
}
