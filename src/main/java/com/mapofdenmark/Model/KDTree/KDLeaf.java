package com.mapofdenmark.Model.KDTree;

import com.mapofdenmark.Model.DistanceUtil;
import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.Parsing.Way;

import java.awt.geom.Point2D;
import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

public class KDLeaf<T extends KDItem> extends KDTree<T> implements Serializable {
    @Serial
    private static final long serialVersionUID = -3912732219861606929L;

    T[] array;
    Bound bound;


    public KDLeaf(T[] array, int depth) {
        super(depth);
        this.array = array;
        bound = new Bound();

        for (T item : array) {
            for (Point2D.Float node : item.getNodes()) {
                float x = node.x;
                float y = node.y;
                bound.setLon(x);
                bound.setLat(y);
            }

        }

    }


    @Override
    public List<T> getItems() {
        return new ArrayList<>(List.of(array));
    }

    @Override
    public T nearest(Point2D.Float searchPoint, float shortestFound, T candidateFound, Set<T> ignoreDuplicate) {
        T candidate = null;
        float currentShorts = Float.POSITIVE_INFINITY;
        for (T item : array) {
            boolean skipThisItem = (ignoreDuplicate != null);
            if (skipThisItem) {
                skipThisItem = ignoreDuplicate.contains(item);
            }
            if (!skipThisItem) {
                float calcShort = DistanceUtil.pointToLineDist(searchPoint, item);
                if (calcShort < currentShorts) {
                    currentShorts = calcShort;
                    candidate = item;
                }
            }
        }

        return (currentShorts < shortestFound) ? candidate : candidateFound;

    }


    @Override
    public List<T> rangeSearch(Bound bound) {
        if (DistanceUtil.isInsideBox(this.bound, bound)) {
            return new ArrayList<>(List.of(array));
        } else if (!DistanceUtil.isOverlapping(this.bound, bound)) {
            return null;
        }


        List<T> overlapping = new ArrayList<>();

        for (T item : array) {
            if (DistanceUtil.isOverlapping(item.getBound(), bound)) {
                overlapping.add(item);
            }
        }

        return overlapping;

    }

    @Override
    public void purge() {
        informationText = "Purging: " + informationText;
        Arrays.fill(array, null);
        array = null;
        bound = null;
    }

    @Override
    public void nodesToCoords() {
        informationText = "Converting nodes to float coords for " + informationText;
        for (T item : array) {
            item.purgeToCoords();
        }
    }
}