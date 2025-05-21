package com.mapofdenmark.Utility;

import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.Graph.GraphADT.Road;
import com.mapofdenmark.Model.KDTree.KDItem;
import com.mapofdenmark.Model.Elements.Node;
import com.mapofdenmark.Model.Elements.Way;

import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

/**
 * Provides methods for spatial calculations:
 * - distances between points and segments
 * - great-circle lengths (Haversine formula)
 * - segment intersections
 * - bounding-box tests
 */
public class DistanceUtil {

    /**
     * Square a float value.
     * @param a input value
     * @return a * a
     */
    public static float squared(float a) {
        return a * a;
    }

    /**
     * Squared Euclidean distance between two points.
     *
     * @param a_x first point X
     * @param a_y first point Y
     * @param b_x second point X
     * @param b_y second point Y
     * @return squared distance
     */
    public static float getEuclideanDistSquared(float a_x, float a_y, float b_x, float b_y) {
        return (squared(a_x - b_x) + squared(a_y - b_y));
    }

    /**
     * Squared distance from a point to a line segment.
     * Projects P onto AB, clamps the projection to [0,1],
     * then measures squared distance to the closest point.
     *<p>
     * Algorithm reference:
     * <a href="https://stackoverflow.com/questions/849211/shortest-distance-between-a-point-and-a-line-segment/1501725#1501725">
     * StackOverflow #1501725</a>
     * and <a href="https://en.wikipedia.org/wiki/Distance_from_a_point_to_a_line">
     * Wikipedia: Distance from a point to a line</a>
     *</p>
     *
     * @param point the query point
     * @param a_x   x-coordinate of segment start
     * @param a_y   y-coordinate of segment start
     * @param b_x   x-coordinate of segment end
     * @param b_y   y-coordinate of segment end
     * @return the minimum squared distance from the point to the segment
     */
    public static float pointToLineDistSquared(Point2D.Float point, float a_x, float a_y, float b_x, float b_y) {

        float lineDistSquared = getEuclideanDistSquared(a_x, a_y, b_x, b_y);
        if (lineDistSquared == 0) {
            // segment is a single point
            return getEuclideanDistSquared(point.x, point.y, a_x, a_y);
        }
        float projection = ((point.x - a_x) * (b_x - a_x) + (point.y - a_y) * (b_y - a_y)) / lineDistSquared;
        projection = Math.max(0, Math.min(1, projection));
        float closestX = a_x + projection * (b_x - a_x);
        float closestY = a_y + projection * (b_y - a_y);
        return getEuclideanDistSquared(point.x, point.y, closestX, closestY);
    }

    /**
     * Distance from a point to a line segment.
     *
     * @param point the query point
     * @param a_x   x-coordinate of segment start
     * @param a_y   y-coordinate of segment start
     * @param b_x   x-coordinate of segment end
     * @param b_y   y-coordinate of segment end
     * @return the minimum distance from the point to the segment
     * @see #pointToLineDistSquared(Point2D.Float, float, float, float, float)
     */
    public static float pointToLineDist(Point2D.Float point, float a_x, float a_y, float b_x, float b_y) {
        return (float) Math.sqrt(pointToLineDistSquared(point, a_x, a_y, b_x, b_y));
    }

    /**
     * Minimum distance from a point to a polyline (list of nodes).
     * Iterates each segment.
     *
     * @param point the query point
     * @param nodes consecutive nodes defining the polyline
     * @return the minimum distance from the point to any segment of the polyline
     */
    public static float pointToLineDist(Point2D.Float point, List<Node> nodes) {

        float currentShortest = Float.MAX_VALUE;
        for (int i = 0; i < nodes.size() - 1; i++) {
            float calcDist = pointToLineDist(point,
                    nodes.get(i).x, nodes.get(i).y,
                    nodes.get(i + 1).x, nodes.get(i + 1).y);
            if (calcDist < currentShortest) {
                currentShortest = calcDist;
            }
        }
        return currentShortest;
    }

    /**
     * Minimum distance from a point to any segment in a KDItem.
     * Supports raw coords or node lists.
     *
     * @param point     the query point
     * @param candidate the KDItem storing either a float[] coords or List<Node>
     * @return the minimum distance from the point to the KDItem's geometry
     * @throws RuntimeException if the KDItem has neither coords nor nodes
     */
    public static float pointToLineDist(Point2D.Float point, KDItem candidate) {
        if (candidate.coords() != null) {
            return pointToLineDist(point, candidate.coords());
        } else if (candidate.getNodes() != null) {
            return pointToLineDist(point, candidate.getNodes());
        } else {
            throw new RuntimeException("No nodes");
        }
    }

    /**
     * Distance from a point to a series of xy pairs in a flat array.
     *
     * @param point  the query point
     * @param coords [x1,y1,x2,y2,...]
     * @return the minimum distance from the point to any segment defined by consecutive pairs
     */
    public static float pointToLineDist(Point2D.Float point, float[] coords) {

        float currentShortest = Float.MAX_VALUE;
        for (int i = 0; i < coords.length - 3; i += 2) {
            float x1 = coords[i];
            float y1 = coords[i + 1];
            float x2 = coords[i + 2];
            float y2 = coords[i + 3];
            float calcDist = pointToLineDist(point, x1, y1, x2, y2);
            if (calcDist < currentShortest) {
                currentShortest = calcDist;
            }
        }
        return currentShortest;
    }

    /**
     * Great-circle distance (Haversine formula) between lat/lon points.
     *<p>
     * See <a href="https://en.wikipedia.org/wiki/Haversine_formula">
     * Wikipedia: Haversine formula</a>
     *</p>
     *
     * @param lat1 latitude of point 1 in degrees
     * @param lon1 longitude of point 1 in degrees
     * @param lat2 latitude of point 2 in degrees
     * @param lon2 longitude of point 2 in degrees
     * @return distance in km (R=6371km)
     */
    public static double distance(double lat1, double lon1, double lat2, double lon2) {
        double r = 6371; // Radius of the earth in km
        double p = Math.PI / 180; // Conversion factor from degrees to radians

        double a = 0.5 - Math.cos((lat2 - lat1) * p) / 2
                + Math.cos(lat1 * p) * Math.cos(lat2 * p)
                * (1 - Math.cos((lon2 - lon1) * p)) / 2;

        return 2 * r * Math.asin(Math.sqrt(a));
    }

    /**
     * Convenience: distance between two Point2D.Float (lat=y, lon=x).
     *
     * @param a first point
     * @param b second point
     * @return distance in km
     */
    public static double distance(Point2D.Float a, Point2D.Float b) {
        return distance(a.y, a.x, b.y, b.x);
    }

    /**
     * Total Haversine length of a node path.
     *
     * @param nodes geo-nodes
     * @return path length in km
     */
    public static double distance(List<Node> nodes) {
        double length = 0;
        for (int i = 0; i < nodes.size() - 1; i++) {
            length += distance(
                    nodes.get(i).y, nodes.get(i).x,
                    nodes.get(i + 1).y, nodes.get(i + 1).x);
        }
        return length;
    }

    /**
     * Shortcut: path length from a Way.
     *
     * @param way a Way
     * @return length in km
     */
    public static double distance(Way way) {
        return distance(way.getNodes());
    }


    /**
     * Intersection of two segments via parametric equations.
     * Returns null if no proper intersection.
     *<p>
     * Method after Paul Bourke:
     * http://paulbourke.net/geometry/pointlineplane/#linesection
     *</p>
     *
     * @param a1 seg A start
     * @param a2 seg A end
     * @param b1 seg B start
     * @param b2 seg B end
     * @return intersection or null
     */
    public static Point2D.Float intersectionOfLineSegments(Point2D.Float a1, Point2D.Float a2,
                                                           Point2D.Float b1, Point2D.Float b2) {
        if (!doLinesIntersect(a1, a2, b1, b2)) {
            return null;
        }
        float u_numerator = (b2.x - b1.x) * (a1.y - b1.y) - (b2.y - b1.y) * (a1.x - b1.x);
        float u_denominator = (b2.y - b1.y) * (a2.x - a1.x) - (b2.x - b1.x) * (a2.y - a1.y);
        float u = u_numerator / u_denominator;
        float x = a1.x + (u * (a2.x - a1.x));
        float y = a1.y + (u * (a2.y - a1.y));
        return new Point2D.Float(x, y);
    }

    /**
     * Check if two segments intersect (interior only).
     *
     * @param a1 seg A start
     * @param a2 seg A end
     * @param b1 seg B start
     * @param b2 seg B end
     * @return true if interiors cross
     */
    public static boolean doLinesIntersect(Point2D.Float a1, Point2D.Float a2,
                                           Point2D.Float b1, Point2D.Float b2) {
        float a_numerator = (b2.x - b1.x) * (a1.y - b1.y) - (b2.y - b1.y) * (a1.x - b1.x);
        float b_numerator = (a2.x - a1.x) * (a1.y - b1.y) - (a2.y - a1.y) * (a1.x - b1.x);
        float u_denominator = (b2.y - b1.y) * (a2.x - a1.x) - (b2.x - b1.x) * (a2.y - a1.y);
        if (u_denominator == 0) {
            return false;
        }
        float a = a_numerator / u_denominator;
        float b = b_numerator / u_denominator;
        return (a > 0 && a < 1 && b > 0 && b < 1);
    }

    /**
     * Check if one box is fully inside another.
     *
     * @param bound1 candidate box
     * @param bound2 container box
     * @return true if inner inside outer
     */
    public static boolean isInsideBox(Bound bound1, Bound bound2) {
        return bound1.getMinLon() >= bound2.getMinLon()
                && bound1.getMaxLon() <= bound2.getMaxLon()
                && bound1.getMinLat() >= bound2.getMinLat()
                && bound1.getMaxLat() <= bound2.getMaxLat();
    }
    /**
     * Check if a point lies inside a box (inclusive).
     *
     * @param point the point
     * @param bound   bounding box
     * @return true if inside
     */
    public static boolean isInsideBox(Point2D point, Bound bound) {
        double lon = point.getX();
        double lat = point.getY();

        return lon >= bound.getMinLon()
                && lon <= bound.getMaxLon()
                && lat >= bound.getMinLat()
                && lat <= bound.getMaxLat();
    }

    /**
     * Check if two axis-aligned boxes overlap at all.
     *
     * @param bound1 first box
     * @param bound2 second box
     * @return true if they intersect
     */
    public static boolean isOverlapping(Bound bound1, Bound bound2) {
        if (bound1.getMaxLon() < bound2.getMinLon() || bound2.getMaxLon() < bound1.getMinLon()) {
            return false;
        }
        if (bound1.getMaxLat() < bound2.getMinLat() || bound2.getMaxLat() < bound1.getMinLat()) {
            return false;
        }
        return true;
    }
}
