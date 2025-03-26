package com.mapofdenmark.Model;

import java.awt.geom.Point2D;

public class DistanceUtil {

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
        float projection = ((point.x - a.x) * (point.x - b.x) + (point.y - a.y) * (point.y - b.y)) / lineDistSquared;
        projection = Math.max(0, Math.min(1, projection));
        float closestX = a.x + projection * (b.x - a.x);
        float closestY = a.y + projection * (b.y - a.y);
        Point2D.Float closestPointOnLine = new Point2D.Float(closestX, closestY);
        return getEuclideanDistSquared(point, closestPointOnLine);
    }

    public static float pointToLineDist(Point2D.Float point, Point2D.Float a, Point2D.Float b) {
        return (float)Math.sqrt(pointToLineDistSquared(point, a, b));
    }
}
