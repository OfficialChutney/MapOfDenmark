package com.mapofdenmark.Model.Parsing;

import java.awt.geom.Point2D;
import java.util.Comparator;

public class FrontSortComparator implements Comparator<Object> {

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
