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
 * Utility class for computing distances and geometric relations between points, line segments,
 * bounding boxes, and ways.
 * <p>
 * Bottom code was found on a StackOverflow thread and changed to work in java.
 * We first tried to do calculation by converting a line segment to a linear graph formula,
 * but it failed when dividing by zero.
 * This works better: <a href="https://stackoverflow.com/questions/849211/shortest-distance-between-a-point-and-a-line-segment/1501725#1501725">...</a>
 */
public class DistanceUtil {

    /**
     * Returns the square of a float value.
     *
     * @param a the value to square
     * @return a * a
     */
    public static float squared(float a) {
        return a * a;
    }

    /**
     * Computes the squared Euclidean distance between two 2D points (a_x, a_y) and (b_x, b_y).
     *
     * @param a_x x-coordinate of first point
     * @param a_y y-coordinate of first point
     * @param b_x x-coordinate of second point
     * @param b_y y-coordinate of second point
     * @return squared distance between the points
     */
    public static float getEuclideanDistSquared(float a_x, float a_y, float b_x, float b_y) {
        return (squared(a_x - b_x) + squared(a_y - b_y));
    }

    /**
     * Computes the squared distance from a point to a line segment defined by endpoints (a_x,a_y) and (b_x,b_y).
     * If the segment collapses to a point, returns the squared distance to that point.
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
     * Computes the distance from a point to a line segment.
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
     * Computes the minimum distance from a point to a polyline defined by a list of nodes.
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
     * Computes the minimum distance from a point to the geometry in a KDItem (either raw coords or nodes).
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
     * Computes the minimum distance from a point to a series of line segments encoded in a flat float array [x1,y1,x2,y2,...].
     *
     * @param point  the query point
     * @param coords flat array of vertex coordinates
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
     * Computes the great-circle distance (in kilometers) between two latitude/longitude points.
     * Uses the Haversine formula with earth radius = 6371 km.
     *
     * @param lat1 latitude of point 1 in degrees
     * @param lon1 longitude of point 1 in degrees
     * @param lat2 latitude of point 2 in degrees
     * @param lon2 longitude of point 2 in degrees
     * @return distance in kilometers
     */
    public static double distance(double lat1, double lon1, double lat2, double lon2) {
        double r = 6371; // Radius of the earth in km
        double p = Math.PI / 180; // Conversion factor from degrees to radians

        double a = 0.5 - Math.cos((lat2 - lat1) * p) / 2
                + Math.cos(lat1 * p) * Math.cos(lat2 * p)
                * (1 - Math.cos((lon2 - lon1) * p)) / 2;

        return 2 * r * Math.asin(Math.sqrt(a));
    }

    public static double distance(Point2D.Float a, Point2D.Float b) {
        return distance(a.y, a.x, b.y, b.x);
    }

    /**
     * Computes the total great-circle length of a path defined by a list of nodes.
     *
     * @param nodes consecutive nodes with x=lon, y=lat
     * @return total path length in kilometers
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
     * Computes the total length of a Way.
     *
     * @param way the Way object containing a node list
     * @return total path length in kilometers
     * @see #distance(List)
     */
    public static double distance(Way way) {
        return distance(way.getNodes());
    }


    /**
     * Computes intersection point of two line segments, or null if they do not intersect.
     * Uses formula from Paul Bourke.
     *
     * @param a1 start of segment A
     * @param a2 end of segment A
     * @param b1 start of segment B
     * @param b2 end of segment B
     * @return intersection point or null
     * @see #doLinesIntersect(Point2D.Float,Point2D.Float,Point2D.Float,Point2D.Float)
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
     * Checks whether two line segments intersect (excluding endpoints overlap).
     *
     * @param a1 start of segment A
     * @param a2 end of segment A
     * @param b1 start of segment B
     * @param b2 end of segment B
     * @return true if segments intersect in their interiors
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
     * Tests whether bound1 is fully inside bound2.
     *
     * @param bound1 inner box
     * @param bound2 outer box
     * @return true if bound1 lies entirely within bound2
     */
    public static boolean isInsideBox(Bound bound1, Bound bound2) {
        return bound1.getMinLon() >= bound2.getMinLon()
                && bound1.getMaxLon() <= bound2.getMaxLon()
                && bound1.getMinLat() >= bound2.getMinLat()
                && bound1.getMaxLat() <= bound2.getMaxLat();
    }
    /**
     * Tests whether a point lies inside (or on) an axis-aligned bounding box.
     *
     * @param point the query point
     * @param bound the bounding box
     * @return true if point.x in [minLon,maxLon] and point.y in [minLat,maxLat]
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
     * Tests whether two bounding boxes overlap (intersect) at all.
     *
     * @param bound1 first box
     * @param bound2 second box
     * @return true if boxes overlap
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
