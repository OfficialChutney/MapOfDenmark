package com.mapofdenmark.Model;

import com.mapofdenmark.Model.KDTree.KDItem;

import java.awt.geom.Point2D;

public class DistanceUtil {


    //Bottom code was made from a StackOverflow found.
    //We first tried to do calculation by converting a line segment to a linear graph formula, but it failed when dividing by zero.
    //This works better: https://stackoverflow.com/questions/849211/shortest-distance-between-a-point-and-a-line-segment/1501725#1501725

    public static float squared(float a) {
        return a * a;
    }

    public static float getEuclideanDistSquared(Point2D.Float a, Point2D.Float b) {
        return ((squared(a.x - b.x) + squared(a.y - b.y)));
    }

    public static float pointToLineDistSquared(Point2D.Float point, Point2D.Float a, Point2D.Float b) {

        float lineDistSquared = getEuclideanDistSquared(a, b); //Get distance of the line segment.
        if(lineDistSquared == 0) { // Check if the line segment has the same a and b point. If so, it is not a line but a point. Then get the distance between the two points.
            return getEuclideanDistSquared(point, a);
        }
        float projection = ((point.x - a.x) * (b.x - a.x) + (point.y - a.y) * (b.y - a.y)) / lineDistSquared;
        projection = Math.max(0, Math.min(1, projection));
        float closestX = a.x + projection * (b.x - a.x);
        float closestY = a.y + projection * (b.y - a.y);
        Point2D.Float closestPointOnLine = new Point2D.Float(closestX, closestY);
        return getEuclideanDistSquared(point, closestPointOnLine);
    }

    public static float pointToLineDist(Point2D.Float point, Point2D.Float a, Point2D.Float b) {
        return (float)Math.sqrt(pointToLineDistSquared(point, a, b));
    }

    public static float pointToLineDist(Point2D.Float[] nodes, Point2D.Float point) {
        float currentShorts = Float.MAX_VALUE;
            for (int i = 0; i < nodes.length - 1; i++) {
                float calcDist = pointToLineDist(point, nodes[i], nodes[i+1]);
                if(calcDist < currentShorts) {
                    currentShorts = calcDist;
                }
            }
        return currentShorts;
    }
}
