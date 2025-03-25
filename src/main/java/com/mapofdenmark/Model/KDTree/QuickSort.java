package com.mapofdenmark.Model.KDTree;

public class QuickSort {

    // This class should not be instantiated.
    private QuickSort() {
    }

    /**
     * Rearranges the array in ascending order, using the natural order.
     *
     * @param a the array to be sorted
     */
    public static void sort(KDItem[] a, boolean sortingX) {
        shuffle(a);
        sort(a, 0, a.length - 1, sortingX);
    }

    // quicksort the subarray from a[lo] to a[hi]
    private static void sort(KDItem[] a, int lo, int hi, boolean sortingX) {
        if (hi <= lo) return;
        int j = partition(a, lo, hi, sortingX);
        sort(a, lo, j - 1, sortingX);
        sort(a, j + 1, hi, sortingX);
    }

    // partition the subarray a[lo..hi] so that a[lo..j-1] <= a[j] <= a[j+1..hi]
    // and return the index j.
    private static int partition(KDItem[] a, int lo, int hi, boolean sortingX) {
        int i = lo;
        int j = hi + 1;
        KDItem v = a[lo];
        while (true) {

            // find item on lo to swap
            while (less(a[++i], v, sortingX)) {
                if (i == hi) break;
            }

            // find item on hi to swap
            while (less(v, a[--j], sortingX)) {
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

    private static void exch(KDItem[] array, int a, int b) {
        KDItem temp = array[a];
        array[a] = array[b];
        array[b] = temp;
    }

    private int uniform(int lo, int hi){
        return lo + uniform(hi - lo);
    }
    private int uniform(int N){
        return (int) (Math.random() * N);
    }

    public static void shuffle(KDItem[] a) {
        for (int i = 0; i < a.length; i++) {
            // choose index uniformly in [0, i]
            int r = (int) (Math.random() * (i + 1));
            KDItem swap = a[r];
            a[r] = a[i];
            a[i] = swap;
        }
    }

    public static boolean less(KDItem a, KDItem b, boolean sortingX) {
        if(sortingX) {
            return a.getFirstNode().x < b.getFirstNode().x;
        } else {
            return a.getFirstNode().y < b.getFirstNode().y;
        }



    }

}
