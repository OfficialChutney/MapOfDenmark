package com.mapofdenmark.Model.KDTree;
import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.Graph.TransportOption;

import java.awt.geom.Point2D;
import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.Set;

/**
 * Abstract base class representing a generic KDTree node or leaf.
 * This class defines the common interface and basic properties for KDTree components,
 * including nearest neighbor search, range search, purging, and node-to-coordinate conversion.
 *
 * @param <T> the type of elements stored in the KDTree, which must implement {@link KDItem}
 */
public abstract class KDTree<T extends KDItem> implements Serializable {
    @Serial
    private static final long serialVersionUID = -1697068511182050702L;

    int currentDepth;
    /**
     * Constructs a KDTree node or leaf at the given depth.
     *
     * @param currentDepth the depth of the current tree node
     */
    public KDTree(int currentDepth) {
        this.currentDepth = currentDepth;
    }

    /**
     * Retrieves all items stored in this KDTree.
     *
     * @return a list of items contained within the tree structure
     */
    public abstract List<T> getItems();

    /**
     * Finds the nearest item to the specified search point, optionally skipping duplicates.
     *
     * @param searchPoint the point from which to search for the nearest item
     * @param shortestFound the current shortest distance found
     * @param candidateFound the current best candidate found
     * @param ignoreDuplicate a set of items to skip from consideration
     * @return the nearest item found that meets the search criteria
     */
    public abstract T nearest(Point2D.Float searchPoint, float shortestFound, T candidateFound, Set<T> ignoreDuplicate, boolean nameCanNull, TransportOption option);

    /**
     * Finds the nearest item to the specified search point.
     *
     * @param searchPoint the point from which to search
     * @return the nearest item found
     */
    public T nearest(Point2D.Float searchPoint) {
        return nearest(searchPoint , Float.POSITIVE_INFINITY, null, null, true, null);
    }

    public T nearest(Point2D.Float searchPoint, TransportOption option) {
        return nearest(searchPoint , Float.POSITIVE_INFINITY, null, null, true, option);
    }

    public T nearest(Point2D.Float searchPoint, boolean nameCanNull) {
        return nearest(searchPoint , Float.POSITIVE_INFINITY, null, null, nameCanNull, null);
    }

    /**
     * Finds the nearest item to the specified search point, excluding any provided in the ignore set.
     *
     * @param searchPoint the point from which to search
     * @param ignoreDuplicate a set of items to exclude from the search
     * @return the nearest non-duplicate item found
     */
    public T nearestNonDuplicate(Point2D.Float searchPoint, Set<T> ignoreDuplicate) {
        return nearest(searchPoint , Float.POSITIVE_INFINITY, null, ignoreDuplicate, true, null);
    }

    /**
     * Returns the current depth of the node in the tree.
     *
     * @return the current node's depth
     */
    public int getCurrentDepth() {
        return currentDepth;
    }

    /**
     * Performs a range search for items that lie within the given boundary.
     *
     * @param bound the bounding box to search within
     * @return a list of items that overlap or are contained in the specified bound
     */
    public abstract List<T> rangeSearch(Bound bound);

    /**
     * Purges memory-intensive references in the tree.
     * This typically nullifies internal data structures to free memory.
     */
    public abstract void purge();

    /**
     * Converts node information to coordinate-based representations,
     * optionally removing high-detail data for highways.
     *
     * @param purgeHighways whether to purge high-detail data for highways
     */
    public abstract void nodesToCoords(boolean purgeHighways);

    /**
     * Convenience method to convert node information to coordinates without purging highways.
     */
    public void nodesToCoords() {
        nodesToCoords(false);
    }
}
