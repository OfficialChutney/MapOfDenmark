package com.mapofdenmark.Model.KDTree;

import com.mapofdenmark.Model.Elements.Address;
import com.mapofdenmark.Model.Graph.GraphADT.Road;
import com.mapofdenmark.Model.Graph.TransportOption;
import com.mapofdenmark.Utility.DistanceUtil;
import com.mapofdenmark.Model.Elements.Bound;

import java.awt.geom.Point2D;
import java.io.Serial;
import java.io.Serializable;
import java.util.*;

/**
 * A leaf node in the KDTree that stores an array of KDItems.
 * It represents a terminal node without further subdivisions.
 *
 * @param <T> the type of KDItem this leaf holds
 */
public class KDLeaf<T extends KDItem> extends KDTree<T> implements Serializable {
    @Serial
    private static final long serialVersionUID = -3912732219861606929L;

    T[] array;
    Bound bound;

    /**
     * Constructs a KDLeaf with the specified array of items and current depth.
     * Calculates the bounding box based on the items.
     *
     * @param array the array of items to be stored
     * @param depth the depth of this node in the tree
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


    @Override
    public List<T> getItems() {
        return new ArrayList<>(List.of(array));
    }


    /**
     * Searches for the nearest item in this leaf to the specified point,
     * excluding duplicates if provided.
     *
     * @param searchPoint     the point to search from
     * @param shortestFound   current shortest distance found
     * @param candidateFound  current closest candidate item
     * @param ignoreDuplicate set of items to ignore during the search
     * @return the closest KDItem or the current candidate if no closer item is found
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
            System.out.println("Address name: " + addressName);
            System.out.println("Road name: " + roadName);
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
     * Performs a range search to find items within or overlapping the given bound.
     *
     * @param bound the bounding box to search within
     * @return a list of overlapping items, or null if none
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
     * Releases memory by nullifying internal references.
     */
    @Override
    public void purge() {
        Arrays.fill(array, null);
        array = null;
        bound = null;
    }

    public Bound getBound() {
        return bound;
    }

    /**
     * Converts nodes to coordinates for each item and optionally purges highway-related data.
     *
     * @param purgeHighways if true, highway-related data is purged
     */
    @Override
    public void nodesToCoords(boolean purgeHighways) {
        for (T item : array) {

            item.purgeToCoords(purgeHighways);
        }
    }
}