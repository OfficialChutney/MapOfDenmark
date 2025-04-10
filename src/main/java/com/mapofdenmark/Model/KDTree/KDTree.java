package com.mapofdenmark.Model.KDTree;
import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.Parsing.Way;

import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public abstract class KDTree<T extends KDItem> {

    int currentDepth;
    int treeDepth;

    public KDTree(int currentDepth) {
        this.currentDepth = currentDepth;
        this.treeDepth = 0;
    }

    public abstract List<T> getItems();

    public abstract T nearest(Point2D.Float searchPoint, float shortestFound, T candidateFound, Set<T> ignoreDuplicate, boolean checkPoint);

    public T nearest(Point2D.Float searchPoint) {
        return nearest(searchPoint , Float.POSITIVE_INFINITY, null, null, false);
    }

    public T nearestNonDuplicate(Point2D.Float searchPoint, Set<T> ignoreDuplicate) {
        return nearest(searchPoint , Float.POSITIVE_INFINITY, null, ignoreDuplicate, true);
    }

    public int getTreeDepth() {
        return treeDepth;
    }

    public int getCurrentDepth() {
        return currentDepth;
    }

    public abstract List<T> rangeSearch(Bound bound, boolean removeNodesOutside);

    public List<T> rangeSearch(Bound bound) { return rangeSearch(bound, false); }

    public List<T> rangeSearch(Way way, boolean removeNodesOutside) {
        return rangeSearch(way.getBound(), removeNodesOutside);
    }

    public abstract void purge();








}
