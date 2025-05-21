package com.mapofdenmark.Model.KDTree;


/**
 * Utility for picking the k-th smallest element by partially sorting an array.
 * <p>
 * It uses a randomized partitioning approach so you don't have to sort the whole array.
 * </p>
 */
public class QuickSelect {

    /**
     * Rearranges the array so that the element at index k is the one you'd see
     * if the array were fully sorted, and all smaller elements come before it.
     * <p>
     * Does nothing else once position k is fixed.
     * </p>
     *
     * @param a     the array to partially sort
     * @param k     the index to place correctly (0-based)
     * @param depth current tree depth for comparing on x or y (used in KD-tree)
     * @throws IllegalArgumentException if k is out of bounds
     */
    public static void sort(Object[] a, int k, int depth) {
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

    // Partition the array around a random pivot so smaller items go left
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


    /**
     * Randomly shuffle the array to avoid worst-case performance. Using Knuth Shuffle
     *
     * @param a the array to shuffle
     */    public static void shuffle(Object[] a) {
        for (int i = 0; i < a.length; i++) {
            // choose index uniformly in [0, i]
            int r = (int) (Math.random() * (i + 1));
            Object swap = a[r];
            a[r] = a[i];
            a[i] = swap;
        }
    }

    /**
     * Compare two items based on their KD-tree splitting axis.
     * <p>
     * On even depths, compares x-coordinates; on odd, y-coordinates.
     * </p>
     *
     * @param a    first item (must be KDItem)
     * @param b    second item
     * @param depth tree depth to pick axis
     * @return true if o1 is "less" than o2 on the chosen axis
     */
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
