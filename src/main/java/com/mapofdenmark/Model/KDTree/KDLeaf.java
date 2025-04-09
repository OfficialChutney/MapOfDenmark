package com.mapofdenmark.Model.KDTree;

import com.mapofdenmark.Model.DistanceUtil;
import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.Parsing.Way;

import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class KDLeaf<T extends KDItem> extends KDTree<T> {

    T[] array;
    Bound bound;


    public KDLeaf(T[] array, int depth) {
        super(depth);
        this.array = array;
        bound = new Bound();


        for (T item : array) {
            for (Point2D.Float node : item.getNodes()) {
                bound.setLon(node.x);
                bound.setLat(node.y);
            }
        }

    }


    @Override
    public List<T> getItems() {
        return new ArrayList<>(List.of(array));
    }

    @Override
    public T nearest(Point2D.Float searchPoint, float shortestFound, T candidateFound, Set<T> ignoreDuplicate, boolean checkPoint) {
        T candidate = null;
        float currentShorts = Float.POSITIVE_INFINITY;
        for (T item : array) {
            boolean skipThisItem = (ignoreDuplicate != null);
            if (skipThisItem) {
                skipThisItem = ignoreDuplicate.contains(item);
            }
            if (!skipThisItem) {
                float calcShort = DistanceUtil.pointToLineDist(item.getNodes(), searchPoint, checkPoint);
                if (calcShort < currentShorts) {
                    currentShorts = calcShort;
                    candidate = item;
                }
            }
        }

        return (currentShorts < shortestFound) ? candidate : candidateFound;

    }


    @Override
    public List<T> rangeSearch(Bound bound, boolean removeNodesOutside) {
        if (DistanceUtil.isInsideBox(this.bound, bound)) {
            return new ArrayList<>(List.of(array));
        } else if (!DistanceUtil.isOverlapping(this.bound, bound)) {
            System.out.println("Reached null " + array[0].getType() + " ID: " + array[0].getID() + " Bound: " + bound.toString());
            return null;
        }

        System.out.println("Reached outside box. " + array[0].getType() + " ID: " + array[0].getID() + " Bound: " + bound.toString());
        List<T> overlapping = new ArrayList<>();

        for (T item : array) {
            if (DistanceUtil.isOverlapping(item.getBound(), bound)) {
                if (!removeNodesOutside || DistanceUtil.isInsideBox(item.getBound(), bound)) {
                    overlapping.add(item);
                } else {
                    overlapping.add((T) item.restructureItem(bound));
                }
            }
        }

        return overlapping;

    }

    @Override
    public void purge() {
        for (int i = 0; i < array.length; i++) {
            array[i] = null;
        }
        array = null;
        bound = null;
    }
}