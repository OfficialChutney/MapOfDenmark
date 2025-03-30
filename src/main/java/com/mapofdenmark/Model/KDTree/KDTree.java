package com.mapofdenmark.Model.KDTree;
import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.Parsing.Way;

import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;

public abstract class KDTree<T extends KDItem> {

    int currentDepth;
    int treeDepth;

    public KDTree(int currentDepth) {
        this.currentDepth = currentDepth;
        this.treeDepth = 0;
    }

    public abstract List<T> getItems();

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

    public abstract List<T> rangeSearch(Bound bound);

    public List<T> rangeSearch(Way way) {
        return rangeSearch(way.getBound());
    }

    public boolean isOverlapping(Bound bound1, Bound bound2) {
        boolean isOverlapping = true;
        if(bound1.getMinLon() <= bound2.getMaxLon() || bound1.getMaxLon() >= bound2.getMinLon()) {
            isOverlapping = false;
        }

        if(bound1.getMinLat() <= bound2.getMaxLat() || bound1.getMaxLat() >= bound2.getMinLat()) {
            isOverlapping = false;
        }

        return isOverlapping;
    }

    public boolean isInsideBox(Bound bound1, Bound bound2) {
        if (bound1.getMinLon() >= bound2.getMinLon() && bound1.getMaxLon() <= bound2.getMaxLon() &&
                bound1.getMinLat() >= bound2.getMinLat() && bound1.getMaxLat() <= bound2.getMaxLat()) {
            //Is strictly inside.
            return true;
        }

        return false;

    }




}
