package com.mapofdenmark.Model.KDTree;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;

public abstract class KDTree<T extends KDItem> {

    int depth;

    public KDTree(int depth) {
        this.depth = depth;
    }

    public abstract ArrayList<T> getItems();

    public abstract T nearest(Point2D.Float searchPoint, float shortestFound, T candidateFound);

    public T nearest(Point2D.Float searchPoint) {
        return nearest(searchPoint , Float.MAX_VALUE, null);
    }




}
