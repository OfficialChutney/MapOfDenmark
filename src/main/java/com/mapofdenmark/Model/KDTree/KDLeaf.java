package com.mapofdenmark.Model.KDTree;

import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;

public class KDLeaf<T extends KDItem> extends KDTree<T> {

    KDItem[] array;

    public KDLeaf(KDItem[] array){
        this.array = array;
    }


    @Override
    public ArrayList<KDItem> getItems() {
        return new ArrayList<>(List.of(array));
    }

    @Override
    public KDItem nearest(Point2D.Float searchPoint, int shortestFound, boolean sortingX) {
        return null;
    }


}
