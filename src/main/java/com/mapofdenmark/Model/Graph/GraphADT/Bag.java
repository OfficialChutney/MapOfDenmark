package com.mapofdenmark.Model.Graph.GraphADT;

import java.io.Serial;
import java.io.Serializable;
import java.util.Iterator;

/**
 * A simple collection that represents a bag (multiset) of items.
 * <p>
 * Items can be added to the bag, and the bag supports iteration over all
 * items in arbitrary order. This implementation uses a singly linked list
 * and supports constant-time insertion.
 * </p>
 *
 * @param <Item> the type of elements in this bag
 */
public class Bag<Item> implements Iterable<Item>, Serializable {
    @Serial
    private static final long serialVersionUID = 3318245483526764327L;

    /** Reference to the first node in the linked list. */
    private Node first;

    /**
     * A node in the singly linked list representing the bag.
     *
     * @implNote This class is Serializable to allow Bag to be Serializable.
     */
    private class Node implements Serializable {
        @Serial
        private static final long serialVersionUID = -4238987290172693712L;
        /** The item stored in this node. */
        Item item;
        /** Reference to the next node in the list. */
        Node next;
    }

    /**
     * Adds an item to this bag. The item is added to the front of the list.
     *
     * @param item the item to add
     */
    public void add(Item item) {
        Node oldFirst = first;
        first = new Node();
        first.item = item;
        first.next = oldFirst;
    }

    /**
     * Returns an iterator that iterates over the items in the bag in arbitrary order.
     *
     * @return an Iterator over items in this bag
     */
    @Override
    public Iterator<Item> iterator() {
        return new BagIterator();
    }

    /**
     * An iterator over the items in the bag.
     */
    private class BagIterator implements Iterator<Item>, Serializable {
        @Serial
        private static final long serialVersionUID = -3113903448829474733L;
        /** The current node in the iteration. */
        private Node current = first;

        /**
         * {@inheritDoc}
         */
        @Override
        public boolean hasNext() {
            return current != null;
        }

        /**
         * {@inheritDoc}
         *
         * @throws java.util.NoSuchElementException if no more items
         */
        @Override
        public Item next() {
            Item item = current.item;
            current = current.next;
            return item;
        }

        /**
         * Removal is not supported.
         */
        @Override
        public void remove() {}
    }
}
