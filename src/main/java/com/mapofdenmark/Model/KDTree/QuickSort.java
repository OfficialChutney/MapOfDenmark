package com.mapofdenmark.Model.KDTree;

import com.mapofdenmark.Model.Parsing.Relation;
import com.mapofdenmark.Model.Parsing.Way;

public class QuickSort {

    // This class should not be instantiated.
    private QuickSort() {
    }

    /**
     * Rearranges the array in ascending order, using the natural order.
     *
     * @param a the array to be sorted
     */
    public static void sort(Object[] a, int depth) {
        shuffle(a);
        sort(a, 0, a.length - 1, depth);
    }

    // quicksort the subarray from a[lo] to a[hi]
    private static void sort(Object[] a, int lo, int hi, int depth) {
        if (hi <= lo) return;
        int j = partition(a, lo, hi, depth);
        sort(a, lo, j - 1, depth);
        sort(a, j + 1, hi, depth);
    }

    // partition the subarray a[lo..hi] so that a[lo..j-1] <= a[j] <= a[j+1..hi]
    // and return the index j.
    private static int partition(Object[] a, int lo, int hi, int depth) {
        int i = lo;
        int j = hi + 1;
        Object v = a[lo];
        while (true) {

            // find item on lo to swap
            while (less(a[++i], v, depth)) {
                if (i == hi) break;
            }

            // find item on hi to swap
            while (less(v, a[--j], depth)) {
                if (j == lo) break;      // redundant since a[lo] acts as sentinel
            }

            // check if pointers cross
            if (i >= j) break;

            exch(a, i, j);
        }

        // put partitioning item v at a[j]
        exch(a, lo, j);

        // now, a[lo .. j-1] <= a[j] <= a[j+1 .. hi]
        return j;
    }

    private static void exch(Object[] array, int a, int b) {
        Object temp = array[a];
        array[a] = array[b];
        array[b] = temp;
    }

    private int uniform(int lo, int hi) {
        return lo + uniform(hi - lo);
    }

    private int uniform(int N) {
        return (int) (Math.random() * N);
    }

    public static void shuffle(Object[] a) {
        for (int i = 0; i < a.length; i++) {
            // choose index uniformly in [0, i]
            int r = (int) (Math.random() * (i + 1));
            Object swap = a[r];
            a[r] = a[i];
            a[i] = swap;
        }
    }

    public static boolean less(Object a, Object b, int depth) {

        if (a instanceof KDItem aItem && b instanceof KDItem bItem) {


            if (depth % 2 == 0) {
                return aItem.getFirstNode().x < bItem.getFirstNode().x;
            } else {
                return aItem.getFirstNode().y < bItem.getFirstNode().y;
            }
        } else {
            return false;
        }


    }

}
