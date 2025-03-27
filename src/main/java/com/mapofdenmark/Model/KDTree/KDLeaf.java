package com.mapofdenmark.Model.KDTree;

import com.mapofdenmark.Model.DistanceUtil;
import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.Parsing.Way;

import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;

public class KDLeaf<T extends KDItem> extends KDTree<T> {

    T[] array;
    float minLon = Float.MAX_VALUE;
    float minLat = Float.MAX_VALUE;
    float maxLon = Float.MIN_VALUE;
    float maxLat = Float.MAX_VALUE;

    public KDLeaf(T[] array, int depth) {
        super(depth);
        this.array = array;

        for (T item : array) {
            for (Point2D.Float node : item.getNodes()) {
                if (node.x < minLon) {
                    minLon = node.x;
                }
                if (node.x > maxLon) {
                    maxLon = node.x;
                }
                if (node.y < minLat) {
                    minLat = node.y;
                }
                if (node.y > maxLat) {
                    maxLat = node.y;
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
        boolean insideMaxLat = bound.getMaxLat() >= maxLat;
        boolean insideMaxLon = bound.getMaxLon() >= maxLon;
        boolean insideMinLat = bound.getMinLat() <= minLat;
        boolean insideMinLon = bound.getMinLon() <= minLon;

        if(insideMaxLat && insideMaxLon && insideMinLat && insideMinLon) {
            return new ArrayList<>(List.of(array));
        }

        List<T> itemsInsideBound = new ArrayList<>();

        for (T item : array) {
            for (Point2D.Float node : item.getNodes()) {

            }
        }


        return null;
    }
}
