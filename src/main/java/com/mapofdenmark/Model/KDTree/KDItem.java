package com.mapofdenmark.Model.KDTree;

import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.Elements.Node;

import java.awt.geom.Point2D;
import java.io.Serializable;
import java.util.List;

public interface KDItem extends Serializable {



    Point2D.Float getFirstNode();

    List<Node> getNodes();

    float[] coords();

    Point2D.Float getLastNode();

    int numOfNodes();

    long getID();

    Bound getBound();

    String getType();

    void purgeToCoords(boolean purgeHighways);

    String getName();
}
