package com.mapofdenmark.Model.Dijkstra.GraphADT;

import java.io.Serial;
import java.io.Serializable;
import java.util.Iterator;

/**
 * A simple collection that holds multiple items, allowing duplicates.
 * <p>
 * Backed by a singly linked list, new items are added in constant time,
 * and you can traverse them in any order with an iterator.
 * </p>
 *
 * @param <Item> the type of elements stored in this bag
 */
public class Bag<Item> implements Iterable<Item>, Serializable {
    @Serial
    private static final long serialVersionUID = 3318245483526764327L;

    /** Points to the first node in the linked list. */
    private Node first;

    /**
     * A node in the singly linked list.  Stores one item and a link to the next node.
     * <p>This nested class is Serializable so that the Bag itself can be serialized.</p>
     */
    private class Node implements Serializable {
        @Serial
        private static final long serialVersionUID = -4238987290172693712L;
        /** The stored element. */
        Item item;
        /** Next node in the chain; null if this is the last node. */
        Node next;
    }

    /**
     * Add an item to the bag.
     * <p>The new item becomes the head of the linked list.</p>
     *
     * @param item the element to add
     */
    public void add(Item item) {
        Node oldFirst = first;
        first = new Node();
        first.item = item;
        first.next = oldFirst;
    }

    /**
     * @return an iterator that walks through all items in the bag in no particular order
     */
    @Override
    public Iterator<Item> iterator() {
        return new BagIterator();
    }

    /**
     * Iterator implementation for Bag.
     * <p>Traverses the linked list from head to tail without supporting removal.</p>
     */
    private class BagIterator implements Iterator<Item>, Serializable {
        @Serial
        private static final long serialVersionUID = -3113903448829474733L;
        /** Next node to return. */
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
         * @throws java.util.NoSuchElementException if called when there are no more items
         */
        @Override
        public Item next() {
            Item item = current.item;
            current = current.next;
            return item;
        }

        /**
         * Removal is not supported by this iterator.
         */
        @Override
        public void remove() {
            throw new UnsupportedOperationException("remove() not supported");
        }
    }
}
