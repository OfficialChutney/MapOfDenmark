package com.mapofdenmark.Model.KDTree;

import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.Elements.Node;
import org.junit.jupiter.api.Test;

import java.awt.geom.Point2D;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class QuickSortTest {

    /**
     * A simple KDItem implementation for testing purposes.
     */
    private static class TestItem implements KDItem {
        private final float x, y;
        private final long id;

        TestItem(float x, float y, long id) {
            this.x = x;
            this.y = y;
            this.id = id;
        }

        @Override
        public Point2D.Float getFirstNode() {
            return new Point2D.Float(x, y);
        }

        @Override
        public List<Node> getNodes() {
            return Collections.emptyList();
        }

        @Override
        public float[] coords() {
            return new float[]{x, y};
        }

        @Override
        public Point2D.Float getLastNode() {
            return getFirstNode();
        }

        @Override
        public int numOfNodes() {
            return 1;
        }

        @Override
        public long getID() {
            return id;
        }

        @Override
        public Bound getBound() {
            // Single-point bound
            return new Bound(x, y, x, y);
        }

        @Override
        public String getType() {
            return "TEST";
        }

        @Override
        public void purgeToCoords(boolean purgeHighways) {
            // no-op
        }

        @Override
        public String getName() {
            return "TestItem" + id;
        }
    }

    @Test
    void testSortEmptyArray() {
        Object[] items = new TestItem[0];
        QuickSort.sort(items, 0);
        assertEquals(0, items.length, "Empty array should remain empty after sort");
    }

    @Test
    void testSortSingleElement() {
        TestItem single = new TestItem(5, 5, 1L);
        Object[] items = new TestItem[]{ single };
        QuickSort.sort(items, 0);
        assertEquals(1, items.length, "Array of one should remain length 1");
        assertSame(single, items[0], "Single element should remain in place");
    }

    @Test
    void testSortByXOnEvenDepth() {
        TestItem a = new TestItem(3, 10, 1L);
        TestItem b = new TestItem(1, 20, 2L);
        TestItem c = new TestItem(2, 15, 3L);
        Object[] items = new TestItem[]{ a, b, c };
        QuickSort.sort(items, 0);
        // At depth 0 (even), sort by x: expect b(1), c(2), a(3)
        assertEquals(1f, ((TestItem)items[0]).getFirstNode().x, "First element should have smallest x");
        assertEquals(2f, ((TestItem)items[1]).getFirstNode().x, "Second element should have middle x");
        assertEquals(3f, ((TestItem)items[2]).getFirstNode().x, "Third element should have largest x");
    }

    @Test
    void testSortByYOnOddDepth() {
        TestItem a = new TestItem(10, 7, 1L);
        TestItem b = new TestItem(20, 5, 2L);
        TestItem c = new TestItem(15, 6, 3L);
        Object[] items = new TestItem[]{ a, b, c };
        QuickSort.sort(items, 1);
        // At depth 1 (odd), sort by y: expect b(5), c(6), a(7)
        assertEquals(5f, ((TestItem)items[0]).getFirstNode().y, "First element should have smallest y");
        assertEquals(6f, ((TestItem)items[1]).getFirstNode().y, "Second element should have middle y");
        assertEquals(7f, ((TestItem)items[2]).getFirstNode().y, "Third element should have largest y");
    }

    @Test
    void testLessMethod() {
        TestItem a = new TestItem(1, 2, 1L);
        TestItem b = new TestItem(3, 4, 2L);
        // Even depth: compare x
        assertTrue(QuickSort.less(a, b, 0), "a.x < b.x should be true at even depth");
        assertFalse(QuickSort.less(b, a, 0), "b.x < a.x should be false at even depth");
        // Odd depth: compare y
        assertTrue(QuickSort.less(a, b, 1), "a.y < b.y should be true at odd depth");
        assertFalse(QuickSort.less(b, a, 1), "b.y < a.y should be false at odd depth");
    }

    @Test
    void testShufflePreservesAllElements() {
        TestItem a = new TestItem(1, 1, 1L);
        TestItem b = new TestItem(2, 2, 2L);
        TestItem c = new TestItem(3, 3, 3L);
        TestItem[] original = new TestItem[]{ a, b, c };
        Object[] copy = original.clone();

        QuickSort.shuffle(copy);

        // After shuffle, all original elements should still be present
        assertTrue(containsAll(copy, original), "Shuffle should preserve all elements");
    }

    // Helper to check all elements present
    private static boolean containsAll(Object[] array, TestItem[] candidates) {
        for (TestItem candidate : candidates) {
            boolean found = false;
            for (Object element : array) {
                if (element == candidate) {
                    found = true;
                    break;
                }
            }
            if (!found) return false;
        }
        return true;
    }
}
