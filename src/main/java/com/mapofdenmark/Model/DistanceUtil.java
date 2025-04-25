package com.mapofdenmark.Model;

import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.KDTree.KDItem;
import com.mapofdenmark.Model.Parsing.Node;
import com.mapofdenmark.Model.Parsing.Way;

import java.awt.geom.Point2D;
import java.util.List;

public class DistanceUtil {


    //Bottom code was made from a StackOverflow found.
    //We first tried to do calculation by converting a line segment to a linear graph formula, but it failed when dividing by zero.
    //This works better: https://stackoverflow.com/questions/849211/shortest-distance-between-a-point-and-a-line-segment/1501725#1501725

    public static float squared(float a) {
        return a * a;
    }

    public static float getEuclideanDistSquared(float a_x, float a_y, float b_x, float b_y) {
        return ((squared(a_x - b_x) + squared(a_y - b_y)));
    }

    public static float pointToLineDistSquared(Point2D.Float point, float a_x, float a_y, float b_x, float b_y) {

        float lineDistSquared = getEuclideanDistSquared(a_x, a_y, b_x, b_y); //Get distance of the line segment.
        if (lineDistSquared == 0) { // Check if the line segment has the same a and b point. If so, it is not a line but a point. Then get the distance between the two points.
            return getEuclideanDistSquared(point.x, point.y, a_x, a_y);
        }
        float projection = ((point.x - a_x) * (b_x - a_x) + (point.y - a_y) * (b_y - a_y)) / lineDistSquared;
        projection = Math.max(0, Math.min(1, projection));
        float closestX = a_x + projection * (b_x - a_x);
        float closestY = a_y + projection * (b_y - a_y);
        return getEuclideanDistSquared(point.x, point.y, closestX, closestY);
    }

    public static float pointToLineDist(Point2D.Float point, float a_x, float a_y, float b_x, float b_y) {
        return (float) Math.sqrt(pointToLineDistSquared(point, a_x, a_y, b_x, b_y));
    }

    public static float pointToLineDist(Point2D.Float point, List<Node> nodes) {

        float currentShorts = Float.MAX_VALUE;

        for (int i = 0; i < nodes.size() - 1; i++) {
            float calcDist = pointToLineDist(point, nodes.get(i).x, nodes.get(i).y, nodes.get(i+1).x, nodes.get(i+1).y);
            if (calcDist < currentShorts) {
                currentShorts = calcDist;
            }
        }

        return currentShorts;
    }

    public static float pointToLineDist(Point2D.Float point, KDItem candidate) {
        if(candidate.coords() != null) {
            return pointToLineDist(point, candidate.coords());
        } else if(candidate.getNodes() != null) {
            return pointToLineDist(point, candidate.getNodes());
        } else {
            throw new RuntimeException("No nodes");
        }
    }

    public static float pointToLineDist(Point2D.Float point, float[] coords) {

        float currentShorts = Float.MAX_VALUE;

        for (int i = 0; i < coords.length - 3; i += 2) {
            float x1 = coords[i];
            float y1 = coords[i + 1];
            float x2 = coords[i + 2];
            float y2 = coords[i + 3];

            float calcDist = pointToLineDist(point,x1, y1, x2, y2);
            if (calcDist < currentShorts) {
                currentShorts = calcDist;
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

    public static double distance(List<Node> nodes) {
        double length = 0;
        for (int i = 0; i < nodes.size() - 1; i++) {

            length += distance(nodes.get(i).y, nodes.get(i).x, nodes.get(i + 1).y, nodes.get(i + 1).x);

        }
        return length;
    }

    public static double distance(Way way) {
        return distance(way.getNodes());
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