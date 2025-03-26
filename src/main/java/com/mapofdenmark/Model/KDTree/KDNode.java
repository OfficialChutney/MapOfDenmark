package com.mapofdenmark.Model.KDTree;
import com.mapofdenmark.Model.DistanceUtil;

import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;

public class KDNode<T extends KDItem> extends KDTree<T> {
    float leftRep, rightRep;
    KDTree<T> leftRef, rightRef = null;

    public KDNode(List<T> items){
        super(0);
        makeTree(convertToArray(items), 25);
    }

    public KDNode(T[] array, int depth, int leafSize){
        super(depth);
        makeTree(array, leafSize);
    }

    private void makeTree(T[] array, int leafSize){
        if(array.length <= leafSize) {
            leftRep = findRep(array, true);
            leftRef = new KDLeaf<>(array, depth+1);
            rightRep = Float.MAX_VALUE;
            rightRef = null;
            return;
        }

        QuickSort.sort(array, depth);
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

        leftRep = findRep(left, true);
        rightRep = findRep(right, false);


        if(left.length < leafSize) {
            leftRef = new KDLeaf<>(left, depth+1);
        } else {
            leftRef = new KDNode<>(left, depth+1, leafSize);
        }

        if(right.length < leafSize) {
            rightRef = new KDLeaf<>(right, depth+1);
        } else {
            rightRef = new KDNode<>(right, depth+1, leafSize);
        }


    }

    public float findRep(KDItem[] array, boolean isLeft) {
        float value = (isLeft) ? Float.MIN_VALUE : Float.MAX_VALUE;

        if(depth%2 == 0){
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


    public T[] convertToArray(List<T> items) {
        T[] array = (T[]) new KDItem[items.size()];

        for (int i = 0; i < array.length; i++) {
            array[i] = items.get(i);
        }

        return array;
    }

    @Override
    public ArrayList<T> getItems() {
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



    @Override
    public T nearest(Point2D.Float searchPoint, float shortestFound, T candidateFound) {

        float distToLeft;
        float distToRight;
        float shortest = shortestFound;

        if(depth%2 == 0) {
            distToLeft = (searchPoint.x > leftRep) ? searchPoint.x - leftRep : 0;
            distToRight = (searchPoint.x < rightRep) ? rightRep - searchPoint.x : 0;
        } else {
            distToLeft = (searchPoint.y > leftRep) ? searchPoint.y - leftRep : 0;
            distToRight = (searchPoint.y < rightRep) ? rightRep - searchPoint.y : 0;
        }

        if(shortestFound < distToRight && shortest < distToLeft) { // The shortest path has already been found in the previous recursion.
            return null;
        }

        if(distToLeft == 0 && leftRef != null) {
            candidateFound = leftRef.nearest(searchPoint, shortest, candidateFound);
            if(candidateFound != null) {
               shortest = DistanceUtil.pointToLineDist(candidateFound.getNodes(), searchPoint);
               if(shortest < distToRight) {
                   return candidateFound;
               }
            }
        }

        if(distToRight == 0 && rightRef != null) {
            candidateFound = rightRef.nearest(searchPoint, shortest, candidateFound);
            if(candidateFound != null) {
                shortest = DistanceUtil.pointToLineDist(candidateFound.getNodes(), searchPoint);
                if(shortest < distToLeft) {
                    return candidateFound;
                }
            }
        }

        if(distToLeft > 0 && leftRef != null) {
            candidateFound = leftRef.nearest(searchPoint, shortest, candidateFound);
            if(candidateFound != null) {
                shortest = DistanceUtil.pointToLineDist(candidateFound.getNodes(), searchPoint);
                if(shortest < distToRight) {
                    return candidateFound;
                }
            }
        }


        if(distToRight > 0 && rightRef != null) {
            candidateFound = rightRef.nearest(searchPoint, shortest, candidateFound);
            if(candidateFound != null) {
                shortest = DistanceUtil.pointToLineDist(candidateFound.getNodes(), searchPoint);
                if(shortest < distToLeft) {
                    return candidateFound;
                }
            }
        }

        return candidateFound; //If it reaches here, then idk what to tell u. Maybe it will return null, but maybe it will return the Kevin Bacon Number of Alessandro. Idk.

    }



}
