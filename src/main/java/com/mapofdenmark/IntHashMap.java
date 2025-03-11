package com.mapofdenmark;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;

public class IntHashMap<T> {

    private int capacity;
    private Node<T>[] table;
    private final float DEFAULT_LOAD_FACTOR = 0.75f;
    int size;

    private final long KNUTH_CONSTANT = 2654435761L;

    @SuppressWarnings("unchecked")
    public IntHashMap(int capacity) {
        this.capacity = capacity;
        table = (Node<T>[]) new Node[capacity];
        size = 0;
    }

    public T get(int key) {
        int index = hashFunction(key);
        Node<T> node = table[index];
        while(node != null) {
            if(node.getKey() == key) {
                return node.getValue();
            } else {
                node = node.next;
            }
        }

        return null;
    }

    public void put(int key, T value) {
        int index = hashFunction(key);

        Node<T> node = new Node<>(key, value, null);

        if(putValue(index, node)) {
            size++;
        }

        if(size > capacity * DEFAULT_LOAD_FACTOR) {
            resize();
        }


    }

    public int size() {
        return size;
    }

    public boolean putValue(int index, Node<T> node) {
        return putValue(table, index, node);
    }

    public boolean putValue(Node<T>[] table, int index, Node<T> node) {

        if(isBucketEmpty(table, index)) {
            table[index] = node;
            return true;
        }

        Node<T> nodeInBucket = table[index];

        while (nodeInBucket != null) {

            if(!nodeInBucket.equals(node)) {
                if(nodeInBucket.getKey() == node.getKey()) {
                    nodeInBucket.value = node.value;
                    return false;
                } else {
                    if(nodeInBucket.next == null) {
                        nodeInBucket.next = node;
                        return true;
                    } else {
                        nodeInBucket = nodeInBucket.next;
                    }

                }
            } else {
                return false;
            }
        }
        return false;

    }
    public void remove(int key) {
        int index = hashFunction(key);
        Node<T> node = table[index];
        Node<T> prev = null;

        while(node != null) {
            if(node.getKey() == key) {
                if(prev == null) {
                    table[index] = node.next;
                } else {
                    prev.next = node.next;
                }
                size--;
                return;
            }

            prev = node;
            node = node.next;

        }

    }

    private boolean isBucketEmpty(Node<T>[] table, int index) {
        return table[index] == null;
    }

    public int hashFunction(int key) {
        return hashFunction(capacity, key);
    }

    //Implementing Knuths Multiplicative Hashing
    public int hashFunction(int capacity, int key) {
            long hash = (key * KNUTH_CONSTANT) & 0xFFFFFFFFL; //Ensures 32-bit.
            return (int) (hash % capacity);
    }

    @SuppressWarnings("unchecked")
    public void resize() {
        int newCapacity = capacity * 2;
        Node<T>[] newTable = (Node<T>[])new Node[newCapacity];
        for (int i = 0; i < capacity; i++) {
            Node<T> node = table[i];

            while(node != null) {
                int index = hashFunction(newCapacity,node.getKey());
                putValue(newTable, index, new Node<>(node.getKey(), node.getValue(), null));
                node = node.next;
            }

        }

        table = newTable;
        capacity = newCapacity;

    }

    static class Node<T> {

        final int key;
        T value;
        Node<T> next;


        public Node(int key, T value, Node<T> next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }

        public final int getKey()        { return key; }
        public final T getValue()      { return value; }

        public final boolean equals(Object o) {
            if (o == this)
                return true;

            return o instanceof IntHashMap.Node<?> n && n.getKey() == key && n.getValue() == value;
        }



    }




}
