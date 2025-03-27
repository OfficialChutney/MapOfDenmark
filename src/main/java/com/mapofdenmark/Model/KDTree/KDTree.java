package com.mapofdenmark.Model.KDTree;
import java.awt.geom.Point2D;
import java.util.ArrayList;

public abstract class KDTree<T extends KDItem> {

    int currentDepth;
    int treeDepth;

    public KDTree(int currentDepth) {
        this.currentDepth = currentDepth;
        this.treeDepth = 0;
    }

    public abstract ArrayList<T> getItems();

    public abstract T nearest(Point2D.Float searchPoint, float shortestFound, T candidateFound);

    public T nearest(Point2D.Float searchPoint) {
        return nearest(searchPoint , Float.MAX_VALUE, null);
    }

    public int getTreeDepth() {
        return treeDepth;
    }

    public int getCurrentDepth() {
        return currentDepth;
    }




}
