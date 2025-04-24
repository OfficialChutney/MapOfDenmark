package com.mapofdenmark.Model.Graph.GraphADT;

import java.io.Serial;
import java.io.Serializable;
import java.util.Iterator;

public class Bag<Item> implements Iterable<Item>, Serializable {
    @Serial
    private static final long serialVersionUID = 3318245483526764327L;

    private Node first;

    private class Node implements Serializable {
        @Serial
        private static final long serialVersionUID = -4238987290172693712L;
        Item item;
        Node next;
    }

    public void add(Item item) {
        Node oldFirst = first;
        first = new Node();
        first.item = item;
        first.next = oldFirst;
    }

    @Override
    public Iterator<Item> iterator() {
        return new BagIterator();
    }

    private class BagIterator implements Iterator<Item>, Serializable {
        @Serial
        private static final long serialVersionUID = -3113903448829474733L;
        private Node current = first;

        @Override
        public boolean hasNext() {
            return current != null;
        }

        @Override
        public Item next() {
            Item item = current.item;
            current = current.next;
            return item;
        }

        @Override
        public void remove() {}
    }
}
