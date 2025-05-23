package com.mapofdenmark.Model.KDTree;


import com.mapofdenmark.Model.Elements.Address;

import java.util.Random;

public class QuickSelect {

    /**
     * Rearranges the array in ascending order, using the natural order.
     *
     * @param a the array to be sorted
     *
     * Worst-case runtime: O(N^2) this only occurs if the shuffle produces a nearly sorted array.
     * Average runtime: O(N) / ~2N
     */
    public static void select(Object[] a, int k, int depth) {
        if (k < 0 || k >= a.length) {
            throw new IllegalArgumentException("index is not between 0 and " + a.length + ": " + k);
        }
        shuffle(a);
        int lo = 0, hi = a.length - 1;
        while (hi > lo) {
            int i = partition(a, lo, hi, depth);
            if      (i > k) hi = i - 1;
            else if (i < k) lo = i + 1;
            else return;
        }
    }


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
    //Worst-case runtime: O(N)

    private static void exch(Object[] array, int a, int b) {
        Object temp = array[a];
        array[a] = array[b];
        array[b] = temp;
    }
    //Worst-case runtime: O(1)


    //Knuth shuffle
    public static void shuffle(Object[] a, Random rnd) {
        for (int i = 0; i < a.length; i++) {
            // choose index uniformly in [0, i]
            int r = rnd.nextInt(i + 1);
            Object swap = a[r];
            a[r] = a[i];
            a[i] = swap;
        }
    }
    //Worst-case runtime: O(N)

    public static void shuffle(Object[] a) {
        shuffle(a, new Random());
    }

    public static boolean less(Object a, Object b, int depth) {

        if (a instanceof KDItem aItem && b instanceof KDItem bItem) {

            if (depth % 2 == 0) {
                return aItem.getFirstNode().x < bItem.getFirstNode().x;
            } else {
                return aItem.getFirstNode().y < bItem.getFirstNode().y;
            }
        } else if(a instanceof Address aAddress && b instanceof Address bAddress) {

            return aAddress.compareTo(bAddress) < 0;
        } else {
            return false;
        }


    }
    //Worst-case runtime: O(1)

}
