package Pathfinding;

import com.mapofdenmark.Model.Dijkstra.GraphADT.UnionFind;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class UnionFindTest {
    private UnionFind uf;
    private static final int N = 10;

    @BeforeEach
    void setUp() {
        uf = new UnionFind(N);
    }

    @Test
    void testInitialRoots() {
        for (int i = 0; i < N; i++) {
            assertEquals(i, uf.find(i), "Each element should be its own root initially");
        }
    }

    @Test
    void testUnionAndFind() {
        uf.union(2, 5);
        assertEquals(uf.find(2), uf.find(5), "2 and 5 should have same root after union");
        uf.union(5, 7);
        int root = uf.find(5);
        assertEquals(root, uf.find(2), "2 and 5 should remain connected");
        assertEquals(root, uf.find(7), "5 and 7 should be connected through union");
    }

    @Test
    void testPathCompression() {
        uf.union(0, 1);
        uf.union(1, 2);
        uf.union(2, 3);
        int rootBefore = uf.find(3);
        uf.find(0);
        uf.find(1);
        assertEquals(rootBefore, uf.find(0), "Path compression should update parent of 0");
        assertEquals(rootBefore, uf.find(1), "Path compression should update parent of 1");
    }

    @Test
    void testInvalidFind() {
        assertThrows(IllegalArgumentException.class, () -> uf.find(-1));
        assertThrows(IllegalArgumentException.class, () -> uf.find(N));
    }

    @Test
    void testInvalidUnion() {
        assertThrows(IllegalArgumentException.class, () -> uf.union(-1, 0));
        assertThrows(IllegalArgumentException.class, () -> uf.union(0, N));
    }

    @Test
    void testComponentCount() {
        Set<Integer> roots = new HashSet<>();
        for (int i = 0; i < N; i++) roots.add(uf.find(i));
        assertEquals(N, roots.size());

        uf.union(0, 1);
        uf.union(2, 3);
        uf.union(1, 2);
        roots.clear();
        for (int i = 0; i < N; i++) roots.add(uf.find(i));
        assertEquals(N - 3, roots.size(), "After 3 unions, components reduce by 3");
    }

    @Test
    void testConstructorNegativeSize() {
        assertThrows(NegativeArraySizeException.class, () -> new UnionFind(-5));
    }
}
