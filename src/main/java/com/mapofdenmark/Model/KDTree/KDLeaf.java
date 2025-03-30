package com.mapofdenmark.Model.KDTree;

import com.mapofdenmark.Model.DistanceUtil;
import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.Parsing.Way;

import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;

public class KDLeaf<T extends KDItem> extends KDTree<T> {

    T[] array;
    Bound bound;


    public KDLeaf(T[] array, int depth) {
        super(depth);
        this.array = array;
        bound = new Bound();


        for (T item : array) {
            for (Point2D.Float node : item.getNodes()) {
                if (node.x < bound.getMinLon()) {
                    bound.setMinLon(node.x);
                }
                if (node.x > bound.getMaxLon()) {
                    bound.setMaxLon(node.x);
                }
                if (node.y < bound.getMinLat()) {
                    bound.setMinLat(node.y);
                }
                if (node.y > bound.getMaxLat()) {
                    bound.setMaxLat(node.y);
                }
            }
        }

    }


    @Override
    public List<T> getItems() {
        return new ArrayList<>(List.of(array));
    }

    @Override
    public T nearest(Point2D.Float searchPoint, float shortestFound, T candidateFound) {
        T candidate = null;
        float currentShorts = Float.MAX_VALUE;
        for (T item : array) {
            float calcShort = DistanceUtil.pointToLineDist(item.getNodes(), searchPoint);
            if (calcShort < currentShorts) {
                currentShorts = calcShort;
                candidate = item;
            }
        }

        return (currentShorts < shortestFound) ? candidate : candidateFound;

    }


    @Override
    public List<T> rangeSearch(Bound bound) {
        if(isInsideBox(this.bound, bound)) {
            return new ArrayList<>(List.of(array));
        } else if(!isOverlapping(this.bound, bound)) {
            return null;
        }

        List<T> overlapping = new ArrayList<>();

        for (T item : array) {
            if(isOverlapping(item.getBound(), bound)) {
                overlapping.add(item);
            }
        }

        return overlapping;

    }
}
