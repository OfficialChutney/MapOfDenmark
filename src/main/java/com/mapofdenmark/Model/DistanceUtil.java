package com.mapofdenmark.Model;

import com.mapofdenmark.Model.Elements.Bound;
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
        if (lineDistSquared == 0) { // Check if the line segment has the same a and b point. If so, it is not a line but a point. Then get the distance between the two points.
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
        return (float) Math.sqrt(pointToLineDistSquared(point, a, b));
    }

    public static float pointToLineDist(Point2D.Float[] nodes, Point2D.Float point, boolean checkPoint) {

        float currentShorts = Float.MAX_VALUE;

        if (!checkPoint) {
            for (int i = 0; i < nodes.length - 1; i++) {
                float calcDist = pointToLineDist(point, nodes[i], nodes[i + 1]);
                if (calcDist < currentShorts) {
                    currentShorts = calcDist;
                }
            }
        } else {
            for (Point2D.Float node : nodes) {
                float calcDist = (float) Math.sqrt(getEuclideanDistSquared(node, point));
                if (calcDist < currentShorts) {
                    currentShorts = calcDist;
                }
            }
        }
        return currentShorts;
    }

    public static double distance(double lat1, double lon1, double lat2, double lon2) {
        double r = 6371; // Radius of the earth in km
        double p = Math.PI / 180; // Conversion factor from degrees to radians

        double a = 0.5 - Math.cos((lat2 - lat1) * p) / 2
                + Math.cos(lat1 * p) * Math.cos(lat2 * p) *
                (1 - Math.cos((lon2 - lon1) * p)) / 2;

        return 2 * r * Math.asin(Math.sqrt(a));
    }


    public static boolean pointInsideBox(Point2D.Float point, Bound bound) {

        return !(point.x > bound.getMaxLon() || point.x < bound.getMinLon() || point.y > bound.getMaxLat() || point.y < bound.getMinLat());


    }


    //Based on calculations found on Paul Bourkes website. Finds the point between 2 intersecting line segments.
    //Source: https://paulbourke.net/geometry/pointlineplane/
    public static Point2D.Float intersectionOfLineSegments(Point2D.Float a1, Point2D.Float a2, Point2D.Float b1, Point2D.Float b2) {

        if (!doLinesIntersect(a1, a2, b1, b2)) {
            return null;
        }

        float u_nominator = (b2.x - b1.x) * (a1.y - b1.y) - (b2.y - b1.y) * (a1.x - b1.x);
        float u_denominator = (b2.y - b1.y) * (a2.x - a1.x) - (b2.x - b1.x) * (a2.y - a1.y);

        float u = u_nominator / u_denominator;

        float x = a1.x + (u * (a2.x - a1.x));
        float y = a1.y + (u * (a2.y - a1.y));

        return new Point2D.Float(x, y);

    }

    public static boolean doLinesIntersect(Point2D.Float a1, Point2D.Float a2, Point2D.Float b1, Point2D.Float b2) {

        float a_nominator = (b2.x - b1.x) * (a1.y - b1.y) - (b2.y - b1.y) * (a1.x - b1.x);
        float b_nominator = (a2.x - a1.x) * (a1.y - b1.y) - (a2.y - a1.y) * (a1.x - b1.x);
        float u_denominator = (b2.y - b1.y) * (a2.x - a1.x) - (b2.x - b1.x) * (a2.y - a1.y);

        if (u_denominator == 0) {
            return false;
        }

        float a = a_nominator / u_denominator;
        float b = b_nominator / u_denominator;

        if (a < 1 && a > 0 && b < 1 && b > 0) {
            return true;
        } else {
            return false;
        }

    }

    public static boolean isInsideBox(Bound bound1, Bound bound2) {
        if (bound1.getMinLon() >= bound2.getMinLon() && bound1.getMaxLon() <= bound2.getMaxLon() &&
                bound1.getMinLat() >= bound2.getMinLat() && bound1.getMaxLat() <= bound2.getMaxLat()) {
            return true;
        }

        return false;

    }

    public static boolean isOverlapping(Bound bound1, Bound bound2) {
        // Check if the boxes are separated along the longitude axis.
        if (bound1.getMaxLon() < bound2.getMinLon() || bound2.getMaxLon() < bound1.getMinLon()) {
            return false;
        }

        // Check if the boxes are separated along the latitude axis.
        if (bound1.getMaxLat() < bound2.getMinLat() || bound2.getMaxLat() < bound1.getMinLat()) {
            return false;
        }

        return true;
    }

}
