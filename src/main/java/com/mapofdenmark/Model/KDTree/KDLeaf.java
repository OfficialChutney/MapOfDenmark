package com.mapofdenmark.Model.KDTree;

import com.mapofdenmark.Model.Elements.Address;
import com.mapofdenmark.Model.Dijkstra.GraphADT.Road;
import com.mapofdenmark.Model.Dijkstra.TransportOption;
import com.mapofdenmark.Utility.DistanceUtil;
import com.mapofdenmark.Model.Elements.Bound;

import java.awt.geom.Point2D;
import java.io.Serial;
import java.io.Serializable;
import java.util.*;

/**
 * A terminal node in the KD-tree that holds a small batch of items.
 * <p>
 * Once you hit a leaf, you just scan its array to find nearest or overlap matches.
 * </p>
 *
 * @param <T> the kind of items this leaf stores
 */
public class KDLeaf<T extends KDItem> extends KDTree<T> implements Serializable {
    @Serial
    private static final long serialVersionUID = -3912732219861606929L;

    T[] array;
    Bound bound;

    /**
     * Wrap an array of items into a leaf at a given depth.
     * Calculates the overall bounding box of those items.
     *
     * @param array items to keep in this leaf
     * @param depth tree depth (unused in a leaf)
     */
    public KDLeaf(T[] array, int depth) {
        super(depth);
        this.array = array;
        bound = new Bound();

        for (T item : array) {
            for (Point2D.Float node : item.getNodes()) {
                float x = node.x;
                float y = node.y;
                bound.setLon(x);
                bound.setLat(y);
            }

        }

    }

    /**
     * Get all items stored here.
     *
     * @return a fresh list of this leaf's items
     */
    @Override
    public List<T> getItems() {
        return new ArrayList<>(List.of(array));
    }


    /**
     * Find the closest item in this leaf to the search point.
     * Skips items in the ignore set and filters by name or transport rules.
     *
     * @param searchPoint     where to measure from
     * @param shortestFound   best distance so far (float)
     * @param candidateFound  current best item
     * @param ignoreDuplicate items to skip
     * @param nameCanNull     if false, only consider named items
     * @param option          transport mode to filter (or null)
     * @return the new best item or the old candidate if none beat it
     */
    @Override
    public T nearest(
            Point2D.Float searchPoint,
            float shortestFound,
            T candidateFound,
            Set<T> ignoreDuplicate,
            boolean nameCanNull,
            TransportOption option
    ) {
        float currentShortest = Float.POSITIVE_INFINITY;
        T best = candidateFound;

        for (T item : array) {
            if (shouldSkip(item, searchPoint, candidateFound, ignoreDuplicate, nameCanNull, option)) {
                continue;
            }

            float distance = DistanceUtil.pointToLineDist(searchPoint, item);
            if (distance < currentShortest) {
                currentShortest = distance;
                best = item;
            }
        }

        return currentShortest < shortestFound ? best : candidateFound;
    }

    // internal filter logic
    private boolean shouldSkip(T item, Point2D.Float searchPoint, T candidateFound, Set<T> ignoreDuplicate, boolean nameCanNull, TransportOption option) {
        // Ignore duplicates
        if (ignoreDuplicate != null && ignoreDuplicate.contains(item)) {
            return true;
        }

        // Null-name filtering
        if (!nameCanNull && item.getName() == null) {
            return true;
        }

        // Transport option filter
        if (option != null && item instanceof Road road) {
            if (!matchesTransportOption(road, option)) {
                return true;
            }
            if (searchPoint instanceof Address address && !matchesAddressName(road, address, candidateFound)) {
                return true;
            }
        }

        return false;
    }

    private boolean matchesTransportOption(Road road, TransportOption option) {
        return switch (option) {
            case BIKE -> road.isBike();
            case WALK -> road.isWalk();
            default -> road.isCar();
        };
    }

    private boolean matchesAddressName(Road road, Address address, T candidateFound) {
        String addressName = address.streetToString().toLowerCase();

        String roadName = Optional.ofNullable(road.getName())
                .map(String::toLowerCase)
                .orElse("");

        // If road name contains the address, prefer it
        if (roadName.contains(addressName)) {
            return true;
        }

        // Otherwise, check if current candidate was a better match
        if (candidateFound instanceof Road currentRoad &&
                currentRoad.getName() != null &&
                currentRoad.getName().toLowerCase().contains(addressName)) {
            return false;
        }

        return true;
    }



    /**
     * Find all items that sit inside or overlap a given box.
     *
     * @param bound the box to search
     * @return matching items or null if none
     */
    @Override
    public List<T> rangeSearch(Bound bound) {
        if (DistanceUtil.isInsideBox(this.bound, bound)) {
            return new ArrayList<>(List.of(array));
        } else if (!DistanceUtil.isOverlapping(this.bound, bound)) {
            return null;
        }

        List<T> overlapping = new ArrayList<>();

        for (T item : array) {
            if (DistanceUtil.isOverlapping(item.getBound(), bound)) {
                overlapping.add(item);
            }
        }

        return overlapping;

    }

    /**
     * Drop references to free memory when done.
     */
    @Override
    public void purge() {
        Arrays.fill(array, null);
        array = null;
        bound = null;
    }

    /**
     * Get this leaf's bounding box.
     *
     * @return the box enclosing all items here
     */
    public Bound getBound() {
        return bound;
    }

    /**
     * Tell each item to turn its node list into coords, then clear them if needed.
     *
     * @param purgeHighways if true, roads will drop extra waypoint info
     */
    @Override
    public void nodesToCoords(boolean purgeHighways) {
        for (T item : array) {

            item.purgeToCoords(purgeHighways);
        }
    }
}