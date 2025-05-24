package com.mapofdenmark.Model.KDTree;

import com.mapofdenmark.Model.Dijkstra.TransportOption;
import com.mapofdenmark.Utility.DistanceUtil;
import com.mapofdenmark.Model.Elements.Bound;

import java.awt.geom.Point2D;
import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * A node in the KDTree that splits data across two branches (left and right) recursively.
 * Used to optimize spatial searches by partitioning the data space.
 *
 * @param <T> the type of KDItem stored in the tree
 */
public class KDNode<T extends KDItem> extends KDTree<T> implements Serializable {
    @Serial
    private static final long serialVersionUID = -8240354512639552172L;

    float closestLeft, closestRight;
    KDTree<T> leftRef, rightRef = null;
    int treeDepth;

    /**
     * Build a KD-tree from a list of items, using default leaf size of 25.
     *
     * @param items the points to index
     *
     * Worst-case runtime: O(N)
     */
    public KDNode(List<T> items) {
        super(0);
        treeDepth = makeTree(convertToArray(items), 25);
    }

    /**
     * Build a KD-tree from a list, stopping splits when a leaf has <= leafSize items.
     *
     * @param items    items to index
     * @param leafSize max items per leaf before stopping
     *
     * Worst-case runtime: O(N)
     */
    public KDNode(List<T> items, int leafSize) {
        super(0);
        treeDepth = makeTree(convertToArray(items), leafSize);
    }

    /**
     * Internal constructor used during recursion.
     *
     * @param array    items at this node
     * @param depth    current tree depth
     * @param leafSize leaf cutoff size
     *
     * Worst-case runtime: O(N)
     */
    public KDNode(T[] array, int depth, int leafSize){
        super(depth);
        treeDepth = makeTree(array, leafSize);
    }

    /**
     * Recursively split the array around median until leaf size reached.
     *
     * @param array    items to partition
     * @param leafSize threshold for creating a leaf node
     * @return max depth of the subtree
     *
     * Worst-case runtime: O(N)
     */
    private int makeTree(T[] array, int leafSize){
        int treeDepth = 0;

        if(array.length <= leafSize) {
            closestLeft = findRep(array, true);
            leftRef = new KDLeaf<>(array, currentDepth +1);
            closestRight = Float.POSITIVE_INFINITY;
            rightRef = null;
            return leftRef.getCurrentDepth();
        }

        QuickSelect.select(array,(array.length + 1) / 2 ,currentDepth);
        @SuppressWarnings("unchecked")
        T[] left = (T[]) new KDItem[(array.length + 1) / 2];
        @SuppressWarnings("unchecked")
        T[] right = (T[]) new KDItem[array.length - left.length];

        for (int i = 0; i < left.length; i++) {
            left[i] = array[i];
        }
        for (int i = 0; i < right.length; i++) {
            right[i] = array[left.length + i];
        }

        closestLeft = findRep(left, true);
        closestRight = findRep(right, false);


        if(left.length < leafSize) {
            leftRef = new KDLeaf<>(left, currentDepth +1);
        } else {
            leftRef = new KDNode<>(left, currentDepth +1, leafSize);
        }

        if(right.length < leafSize) {
            rightRef = new KDLeaf<>(right, currentDepth +1);
        } else {
            rightRef = new KDNode<>(right, currentDepth +1, leafSize);
        }

        if(leftRef.getCurrentDepth() < rightRef.getCurrentDepth()) {
            return rightRef.getCurrentDepth();
        } else {
            return leftRef.getCurrentDepth();
        }

    }

    /**
     * Finds the representative coordinate value to use for node splitting.
     *
     * @param array the array of items to evaluate
     * @param isLeft indicates whether this is the left or right child node
     * @return the max or min coordinate based on dimension and direction
     *
     * Worst-case runtime: O(K * M) | K = items in array, M = nodes per item
     */
    public float findRep(KDItem[] array, boolean isLeft) {
        float value = (isLeft) ? Float.NEGATIVE_INFINITY : Float.POSITIVE_INFINITY;

        if(currentDepth %2 == 0){
            if(isLeft) {
                for(KDItem item : array) {
                    for(Point2D.Float node: item.getNodes()){
                        if(node.x > value){
                            value = node.x;
                        }
                    }
                }
            } else {
                for(KDItem item : array){
                    for(Point2D.Float node: item.getNodes()){
                        if(node.x < value){
                            value = node.x;
                        }
                    }
                }

            }
        } else{
            if(isLeft) {
                for(KDItem item : array){
                    for(Point2D.Float node: item.getNodes()){
                        if(node.y > value){
                            value = node.y;
                        }
                    }
                }
            } else{
                for(KDItem item : array){
                    for(Point2D.Float node: item.getNodes()){
                        if(node.y < value){
                            value = node.y;
                        }
                    }
                }

            }

        }

        return value;

    }

    /**
     * Turn a list into a raw array for internal processing.
     *
     * @param items to convert
     * @return array of the same items
     *
     * Worst-case runtime: O(N)
     */
    public T[] convertToArray(List<T> items) {
        T[] array = (T[]) new KDItem[items.size()];

        for (int i = 0; i < array.length; i++) {
            array[i] = items.get(i);
        }

        return array;
    }

    /**
     * Gather all items from both subtrees.
     *
     * @return combined list or null if no branches
     *
     * Worst-case runtime: O(N)
     */
    @Override
    public List<T> getItems() {
        if(leftRef == null && rightRef == null) {
            return null;
        }

        ArrayList<T> items = new ArrayList<>();

        if(leftRef != null) {
            items.addAll(leftRef.getItems());
        }
        if(rightRef != null) {
            items.addAll(rightRef.getItems());
        }
        return items;
    }

    /**
     * Walk branches to find the nearest item to the point.
     *
     * @param searchPoint    reference point
     * @param shortestFound  best distance so far
     * @param candidateFound best item so far
     * @param ignoreDuplicate items to skip
     * @param nameCanNull    allow unnamed items?
     * @param option         transport filter
     * @return new best item or previous candidate
     *
     * Worst-case runtime: O(N)
     */
    @Override
    public T nearest(Point2D.Float searchPoint, float shortestFound, T candidateFound, Set<T> ignoreDuplicate, boolean nameCanNull, TransportOption option) {

        float distToLeft;
        float distToRight;
        float shortest = shortestFound;

        if(currentDepth %2 == 0) {
            distToLeft = (searchPoint.x > closestLeft) ? Math.abs(searchPoint.x - closestLeft) : 0;
            distToRight = (searchPoint.x < closestRight) ? Math.abs(closestRight - searchPoint.x) : 0;
        } else {
            distToLeft = (searchPoint.y > closestLeft) ? Math.abs(searchPoint.y - closestLeft) : 0;
            distToRight = (searchPoint.y < closestRight) ? Math.abs(closestRight - searchPoint.y) : 0;
        }

        if(shortestFound < distToRight && shortest < distToLeft) { // The shortest path has already been found in the previous recursion.
            return null;
        }

        if(distToLeft == 0 && leftRef != null) {
            candidateFound = leftRef.nearest(searchPoint, shortest, candidateFound, ignoreDuplicate, nameCanNull, option);
            if(candidateFound != null) {
               shortest = DistanceUtil.pointToLineDist(searchPoint, candidateFound);
               if(shortest < distToRight) {
                   return candidateFound;
               }
            }
        }

        if(distToRight == 0 && rightRef != null) {
            candidateFound = rightRef.nearest(searchPoint, shortest, candidateFound, ignoreDuplicate, nameCanNull, option);
            if(candidateFound != null) {
                shortest = DistanceUtil.pointToLineDist(searchPoint, candidateFound);
                if(shortest < distToLeft) {
                    return candidateFound;
                }
            }
        }

        if(distToLeft > 0 && leftRef != null) {
            candidateFound = leftRef.nearest(searchPoint, shortest, candidateFound, ignoreDuplicate, nameCanNull, option);
            if(candidateFound != null) {
                shortest = DistanceUtil.pointToLineDist(searchPoint, candidateFound);
                if(shortest < distToRight) {
                    return candidateFound;
                }
            }
        }


        if(distToRight > 0 && rightRef != null) {
            candidateFound = rightRef.nearest(searchPoint, shortest, candidateFound, ignoreDuplicate, nameCanNull, option);
            if(candidateFound != null) {
                shortest = DistanceUtil.pointToLineDist(searchPoint, candidateFound);
                if(shortest < distToLeft) {
                    return candidateFound;
                }
            }
        }

        return candidateFound; //If it reaches here, then it returns the candidate that was passed in as an argument.

    }

    /**
     * Collect items whose bounds overlap the query box.
     *
     * @param bound query rectangle
     * @return items overlapping the box
     *
     * Worst-case runtime: O(N)
     */
    @Override
    public List<T> rangeSearch(Bound bound) {
        List<T> items = new ArrayList<>();

        if (currentDepth % 2 == 0) {

            if(leftRef != null && closestLeft >= bound.getMinLon()) {
                List<T> tempItems = leftRef.rangeSearch(bound);
                if(tempItems != null) {
                    items.addAll(tempItems);
                }
            }

            if(rightRef != null && closestRight <= bound.getMaxLon()) {
                List<T> tempItems = rightRef.rangeSearch(bound);
                if(tempItems != null) {
                    items.addAll(tempItems);
                }
            }


        } else {

            if(leftRef != null && closestLeft >= bound.getMinLat()) {
                List<T> tempItems = leftRef.rangeSearch(bound);
                if(tempItems != null) {
                    items.addAll(tempItems);
                }
            }


            if(rightRef != null && closestRight <= bound.getMaxLat()) {
                List<T> tempItems = rightRef.rangeSearch(bound);
                if(tempItems != null) {
                    items.addAll(tempItems);
                }
            }
        }

        return items;


    }

    /**
     * Free memory by purging child subtrees.
     *
     * Worst-case runtime: O(N)
     */
    @Override
    public void purge() {
        if(leftRef != null) {
            leftRef.purge();
            leftRef = null;
        }

        if(rightRef != null) {
            rightRef.purge();
            rightRef = null;
        }
    }

    /**
     * Push down coordinate conversion to children.
     *
     * @param purgeHighways whether to clear highway data
     *
     * Worst-case runtime: O(N)
     */
    @Override
    public void nodesToCoords(boolean purgeHighways) {
        if(leftRef != null) {
            leftRef.nodesToCoords(purgeHighways);
        }
        if(rightRef != null) {
            rightRef.nodesToCoords(purgeHighways);
        }
    }

    public KDTree<T> getLeftRef() {
        return leftRef;
    }
    public KDTree<T> getRightRef() {
        return rightRef;
    }
}
