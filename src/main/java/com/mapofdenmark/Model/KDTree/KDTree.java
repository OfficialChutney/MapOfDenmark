package com.mapofdenmark.Model.KDTree;
import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.Djikstra.TransportOption;

import java.awt.geom.Point2D;
import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.Set;

/**
 * Common base for KD-tree nodes and leaves.
 * <p>
 * Defines how to find nearest items, search by area, and clear memory.
 * </p>
 *
 * @param <T> type of items in the tree (must implement KDItem)
 */
public abstract class KDTree<T extends KDItem> implements Serializable {
    @Serial
    private static final long serialVersionUID = -1697068511182050702L;

    int currentDepth;
    /**
     * Create a tree node at a given depth.
     *
     * @param currentDepth how deep this node is
     */
    public KDTree(int currentDepth) {
        this.currentDepth = currentDepth;
    }

    /**
     * Get every item stored under this node.
     *
     * @return list of items in this subtree
     */
    public abstract List<T> getItems();

    /**
     * Find the closest item to a point, with options to skip duplicates
     * and filter by transport mode or naming.
     *
     * @param searchPoint    point to measure from
     * @param shortestFound  best distance seen so far
     * @param candidateFound current best item
     * @param ignoreDuplicate items to skip
     * @param nameCanNull    allow unnamed items?
     * @param option         transport filter (or null)
     * @return nearest matching item or the original candidate
     */
    public abstract T nearest(Point2D.Float searchPoint, float shortestFound, T candidateFound, Set<T> ignoreDuplicate, boolean nameCanNull, TransportOption option);

    /**
     * Quick nearest lookup with no filters.
     *
     * @param searchPoint point to measure from
     * @return closest item found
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

    public int getCurrentDepth() {
        return currentDepth;
    }

    /**
     * Find items within or overlapping a given box.
     *
     * @param bound area to search
     * @return list of found items (empty or null if none)
     */
    public abstract List<T> rangeSearch(Bound bound);

    /**
     * Drop large internal references to free up memory.
     */
    public abstract void purge();

    /**
     * Convert stored nodes to simple coordinate arrays,
     * optionally clearing highway detail.
     *
     * @param purgeHighways if true, remove highway extras
     */
    public abstract void nodesToCoords(boolean purgeHighways);


    /**
     * Shortcut to nodesToCoords(false).
     */
    public void nodesToCoords() {
        nodesToCoords(false);
    }
}
