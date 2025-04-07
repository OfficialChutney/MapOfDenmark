package com.mapofdenmark.Model.KDTree;

import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.Parsing.Node;

import java.awt.geom.Point2D;

public interface KDItem {



    Point2D.Float getFirstNode();

    Point2D.Float[] getNodes();

    Point2D.Float getLastNode();

    int numOfNodes();

    long getID();

    Bound getBound();

    KDItem restructureItem(Bound bound);

    String getType();

}
