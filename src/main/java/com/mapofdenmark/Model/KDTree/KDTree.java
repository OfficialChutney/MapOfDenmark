package com.mapofdenmark.Model.KDTree;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;

public abstract class KDTree<T extends KDItem> {


    public abstract ArrayList<KDItem> getItems();

    public abstract KDItem nearest(Point2D.Float searchPoint, int shortestFound, boolean sortingX);




    public float squared(float a) {
        return a * a;
    }

    public float getEuclideanDistSquared(Point2D.Float a, Point2D.Float b) {
        return ((squared(a.x - b.x) + squared(a.y - b.y)));


    }
}
