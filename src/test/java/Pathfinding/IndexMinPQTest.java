package Pathfinding;

import com.mapofdenmark.Model.Djikstra.GraphADT.IndexMinPQ;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Iterator;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class IndexMinPQTest {
    private IndexMinPQ<Integer> pq;

    @BeforeEach
    void setUp() {
        pq = new IndexMinPQ<>(5);
    }

    @Test
    void testIsEmptyAndSize() {
        assertTrue(pq.isEmpty());
        assertEquals(0, pq.size());
        pq.insert(0, 42);
        assertFalse(pq.isEmpty());
        assertEquals(1, pq.size());
    }

    @Test
    void testInsertAndMin() {
        pq.insert(2, 50);
        pq.insert(1, 10);
        pq.insert(4, 30);
        assertEquals(3, pq.size());
        assertTrue(pq.contains(1));
        assertFalse(pq.contains(3));

        assertEquals(1, pq.minIndex());
        assertEquals(10, pq.minKey());
    }

    @Test
    void testDelMin() {
        pq.insert(0, 25);
        pq.insert(3, 15);
        pq.insert(4, 20);
        assertEquals(3, pq.size());

        int min = pq.delMin();
        assertEquals(3, min);
        assertEquals(2, pq.size());
        assertFalse(pq.contains(3));

        assertEquals(4, pq.minIndex());
        assertEquals(20, pq.minKey());
    }

    @Test
    void testKeyOfAndException() {
        pq.insert(2, 100);
        assertEquals(100, pq.keyOf(2));
        assertThrows(IllegalArgumentException.class, () -> pq.keyOf(-1));
        assertThrows(NoSuchElementException.class, () -> pq.keyOf(1));
    }

    @Test
    void testChangeKey() {
        pq.insert(0, 5);
        pq.insert(1, 15);
        pq.changeKey(1, 3);
        assertEquals(1, pq.minIndex());
        assertEquals(3, pq.minKey());
        pq.changeKey(1, 20);
        assertEquals(0, pq.minIndex());
        assertEquals(5, pq.minKey());
    }

    @Test
    void testDecreaseKey() {
        pq.insert(0, 25);
        pq.insert(3, 15);
        pq.insert(4, 20);
        assertEquals(3, pq.size());

        pq.decreaseKey(3, 5);

        assertEquals(3, pq.delMin());
    }

    @Test
    void testincreaseKey() {
        pq.insert(0, 25);
        pq.insert(3, 15);
        pq.insert(4, 20);
        assertEquals(3, pq.size());

        pq.increaseKey(3, 40);

        assertEquals(40, pq.keyOf(3));
    }

    @Test
    void testDecreaseKeyIllegal() {
        pq.insert(0, 10);
        assertThrows(IllegalArgumentException.class, () -> pq.decreaseKey(0, 10));
        assertThrows(IllegalArgumentException.class, () -> pq.decreaseKey(0, 20));
        assertThrows(NoSuchElementException.class, () -> pq.decreaseKey(1, 5));
    }

    @Test
    void testIncreaseKeyIllegal() {
        pq.insert(0, 10);
        assertThrows(IllegalArgumentException.class, () -> pq.increaseKey(0, 10));
        assertThrows(IllegalArgumentException.class, () -> pq.increaseKey(0, 5));
        assertThrows(NoSuchElementException.class, () -> pq.increaseKey(1, 20));
    }

    @Test
    void testDelete() {
        pq.insert(0, 7);
        pq.insert(1, 3);
        pq.insert(2, 9);
        assertTrue(pq.contains(1));
        pq.delete(1);
        assertFalse(pq.contains(1));
        assertEquals(2, pq.size());
        assertEquals(0, pq.minIndex());
        assertEquals(7, pq.minKey());
    }

    @Test
    void testExceptionsOnEmpty() {
        assertThrows(NoSuchElementException.class, () -> pq.minIndex());
        assertThrows(NoSuchElementException.class, () -> pq.minKey());
        assertThrows(NoSuchElementException.class, () -> pq.delMin());
    }

    @Test
    void testInvalidIndexOperations() {
        assertThrows(IllegalArgumentException.class, () -> new IndexMinPQ<Integer>(-1));
        assertThrows(IllegalArgumentException.class, () -> pq.insert(-1, 1));
        assertThrows(IllegalArgumentException.class, () -> pq.insert(5, 1));
        pq.insert(0, 1);
        assertThrows(IllegalArgumentException.class, () -> pq.insert(0, 2));
    }

    @Test
    void testIteratorOrderAndExceptions() {
        pq.insert(2, 20);
        pq.insert(0, 5);
        pq.insert(1, 15);

        Iterator<Integer> it = pq.iterator();
        assertTrue(it.hasNext());
        assertEquals(0, it.next());
        assertTrue(it.hasNext());
        assertEquals(1, it.next());
        assertTrue(it.hasNext());
        assertEquals(2, it.next());
        assertFalse(it.hasNext());
        assertThrows(NoSuchElementException.class, it::next);
        assertThrows(UnsupportedOperationException.class, it::remove);
    }
}