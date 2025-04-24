package com.mapofdenmark.Model.KDTree;
import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.Parsing.ElementTypes;
import com.mapofdenmark.Model.Parsing.ProgressItem;
import com.mapofdenmark.Model.Parsing.Way;

import java.awt.geom.Point2D;
import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public abstract class KDTree<T extends KDItem> implements Serializable, ProgressItem {
    @Serial
    private static final long serialVersionUID = -1697068511182050702L;

    int currentDepth;
    int treeDepth;
    String informationText;

    public KDTree(int currentDepth) {
        this.currentDepth = currentDepth;
        this.treeDepth = 0;
    }

    public KDTree(int currentDepth, String informationText) {
        this.currentDepth = currentDepth;
        this.treeDepth = 0;
        this.informationText = "Creating KDTree for type: " + informationText;
    }

    public abstract List<T> getItems();

    public abstract T nearest(Point2D.Float searchPoint, float shortestFound, T candidateFound, Set<T> ignoreDuplicate);

    public T nearest(Point2D.Float searchPoint) {
        return nearest(searchPoint , Float.POSITIVE_INFINITY, null, null);
    }

    public T nearestNonDuplicate(Point2D.Float searchPoint, Set<T> ignoreDuplicate) {
        return nearest(searchPoint , Float.POSITIVE_INFINITY, null, ignoreDuplicate);
    }

    public int getTreeDepth() {
        return treeDepth;
    }

    public int getCurrentDepth() {
        return currentDepth;
    }

    public abstract List<T> rangeSearch(Bound bound);

    public abstract void purge();

    public abstract void nodesToCoords();

    @Override
    public String informationText() {
        return informationText;
    }
}
