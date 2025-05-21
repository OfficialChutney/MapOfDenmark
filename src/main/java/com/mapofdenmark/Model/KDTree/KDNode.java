package com.mapofdenmark.Model.KDTree;

import com.mapofdenmark.Model.Graph.TransportOption;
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
     * Constructs a KDNode from a list of items using a default leaf size.
     *
     * @param items the list of items to build the tree with
     */
    public KDNode(List<T> items) {
        super(0);
        treeDepth = makeTree(convertToArray(items), 25);
    }

    /**
     * Constructs a KDNode from a list of items with a specified leaf size.
     *
     * @param items the list of items to build the tree with
     * @param leafSize the maximum size of a leaf node
     */
    public KDNode(List<T> items, int leafSize) {
        super(0);
        treeDepth = makeTree(convertToArray(items), leafSize);
    }

    /**
     * Constructs a KDNode with a specified array, current depth, and leaf size.
     *
     * @param array the array of items to build the tree with
     * @param depth the current depth in the tree
     * @param leafSize the maximum size of a leaf node
     */
    public KDNode(T[] array, int depth, int leafSize){
        super(depth);
        treeDepth = makeTree(array, leafSize);
    }

    /**
     * Recursively builds the KDTree.
     *
     * @param array the array of items to build from
     * @param leafSize the size threshold for creating leaf nodes
     * @return the maximum depth of the constructed tree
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

        QuickSelect.sort(array,(array.length + 1) / 2 ,currentDepth);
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
     * Converts a list of items into an array.
     *
     * @param items the list to convert
     * @return an array of KDItems
     */
    public T[] convertToArray(List<T> items) {
        T[] array = (T[]) new KDItem[items.size()];

        for (int i = 0; i < array.length; i++) {
            array[i] = items.get(i);
        }

        return array;
    }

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
     * Finds the nearest item to a given point, recursively traversing branches.
     *
     * @param searchPoint the point to search from
     * @param shortestFound current shortest distance found
     * @param candidateFound current best candidate item
     * @param ignoreDuplicate set of items to skip
     * @return the nearest KDItem to the search point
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
     * Performs a range search for items that overlap or are contained in the given bound.
     *
     * @param bound the search bounding box
     * @return list of matching KDItems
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
     * Releases memory by nullifying subtree references.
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
     * Delegates coordinate transformation to child nodes.
     *
     * @param purgeHighways whether to purge highway data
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
