package com.mapofdenmark.Model.KDTree;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;

public class KDNode<T extends KDItem> extends KDTree<T> {
    float leftRep, rightRep;
    KDTree<T> leftRef, rightRef = null;


    public KDNode(List<T> items){
        makeTree(convertToArray(items), true, 25);
    }

    public KDNode(KDItem[] array, boolean sortingX, int leafSize){
        makeTree(array, sortingX, leafSize);
    }

    private void makeTree(KDItem[] array, boolean sortingX, int leafSize){
        if(array.length <= leafSize) {

            rightRep = Float.MAX_VALUE;
        }

        QuickSort.sort(array, sortingX);
        KDItem[] left = new KDItem[(array.length + 1) / 2];
        KDItem[] right = new KDItem[array.length - left.length];

        for (int i = 0; i < left.length; i++) {
            left[i] = array[i];
        }
        for (int i = 0; i < right.length; i++) {
            right[i] = array[left.length + i];
        }

        leftRep = findRep(left, true, sortingX);
        rightRep = findRep(right, false, sortingX);


        if(left.length < leafSize) {
            leftRef = new KDLeaf<T>(left);
        } else {
            leftRef = new KDNode<T>(left, !sortingX, leafSize);
        }

        if(right.length < leafSize) {
            rightRef = new KDLeaf<>(right);
        } else {
            rightRef = new KDNode<T>(right, !sortingX, leafSize);
        }


    }

    public float findRep(KDItem[] array, boolean isLeft, boolean sortingX) {
        float value = (isLeft) ? Float.MIN_VALUE : Float.MAX_VALUE;

        if(sortingX){
            if(isLeft) {
                for(KDItem item : array){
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


    public KDItem[] convertToArray(List<T> items) {
        KDItem[] array = new KDItem[items.size()];

        for (int i = 0; i < array.length; i++) {
            array[i] = (KDItem) items.get(i);
        }

        return array;
    }

    @Override
    public ArrayList<KDItem> getItems() {
        if(leftRef == null && rightRef == null) {
            return null;
        }

        ArrayList<KDItem> items = new ArrayList<>();

        if(leftRef != null) {
            items.addAll(leftRef.getItems());
        }
        if(rightRef != null) {
            items.addAll(rightRef.getItems());
        }
        return items;
    }

    @Override
    public KDItem nearest(Point2D.Float searchPoint, int shortestFound, boolean sortingX) {
        return null;
    }
}
