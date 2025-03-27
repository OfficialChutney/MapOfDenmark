package com.mapofdenmark.Model.KDTree;

import com.mapofdenmark.Model.DistanceUtil;

import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;

public class KDLeaf<T extends KDItem> extends KDTree<T> {

    T[] array;

    public KDLeaf(T[] array, int depth){
        super(depth);
        this.array = array;
    }


    @Override
    public ArrayList<T> getItems() {
        return new ArrayList<>(List.of(array));
    }

    @Override
    public T nearest(Point2D.Float searchPoint, float shortestFound, T candidateFound) {
        T candidate = null;
        float currentShorts = Float.MAX_VALUE;
        for (T item : array) {
            float calcShort = DistanceUtil.pointToLineDist(item.getNodes(), searchPoint);
            if(calcShort < currentShorts) {
                currentShorts = calcShort;
                candidate = item;
            }
        }

        return (currentShorts < shortestFound) ? candidate : candidateFound;




    }


}
