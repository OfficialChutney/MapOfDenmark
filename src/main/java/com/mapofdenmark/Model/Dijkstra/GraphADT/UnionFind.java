package com.mapofdenmark.Model.Dijkstra.GraphADT;

import java.io.Serial;
import java.io.Serializable;
/**
 * A simple Union-Find (disjoint set) data structure.
 * <p>
 * Lets you group items and quickly check if two items are in the same group.
 * </p>
 */
/**
 * Quick way to group items and check if they belong together.
 * <p>
 * You can join two items into one set with <em>union</em>,
 * and find a representative member of an item’s set with <em>find</em>.
 * This uses size-based linking and path compression so both operations
 * are very fast in practice.</p>
 * <p>
 * For full details, see Section 1.5 of <i>Algorithms, 4th Edition</i>
 * by Sedgewick &amp; Wayne:
 * https://algs4.cs.princeton.edu/15uf
 * </p>
 *
 * @author Robert Sedgewick
 * @author Kevin Wayne
 */
public class UnionFind implements Serializable {
    @Serial
    private static final long serialVersionUID = 7812947128374987123L;

    private int[] parent;  // parent[i] = parent of i
    private int[] size;    // size[i] = number of sites in tree rooted at i

    /**
     * Create a UnionFind for n items (0 through n-1).
     * Each item starts in its own group.
     *
     * @param n number of items
     * @throws IllegalArgumentException if n is negative
     */
    public UnionFind(int n) {
        parent = new int[n];
        size = new int[n];
        for (int i = 0; i < n; i++) {
            parent[i] = i;
            size[i] = 1;
        }
    }

    /**
     * Find which group an item belongs to.
     * Also compresses the path for faster future lookups.
     *
     * @param p the item to find
     * @return the group leader of p
     * @throws IllegalArgumentException if p is out of range
     */
    public int find(int p) {
        validate(p);
        int root = p;
        while (root != parent[root])
            root = parent[root];
        while (p != root) {
            int newp = parent[p];
            parent[p] = root;
            p = newp;
        }
        return root;
    }

    /**
     * Check if two items are in the same group.
     *
     * @param p first item
     * @param q second item
     * @return true if p and q share a group
     * @deprecated use two calls to {@link #find(int)} instead
     */
    @Deprecated
    public boolean connected(int p, int q) {
        return find(p) == find(q);
    }

    // validate that p is a valid index
    private void validate(int p) {
        int n = parent.length;
        if (p < 0 || p >= n) {
            throw new IllegalArgumentException("index " + p + " is not between 0 and " + (n - 1));
        }
    }

    /**
     * Merge the groups of two items.
     *
     * @param p first item
     * @param q second item
     * @throws IllegalArgumentException if p or q is out of range
     */
    public void union(int p, int q) {
        int rootP = find(p);
        int rootQ = find(q);
        if (rootP == rootQ) return;

        // make smaller root point to larger one
        if (size[rootP] < size[rootQ]) {
            parent[rootP] = rootQ;
            size[rootQ] += size[rootP];
        } else {
            parent[rootQ] = rootP;
            size[rootP] += size[rootQ];
        }
    }
}