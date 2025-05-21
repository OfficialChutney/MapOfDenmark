package com.mapofdenmark.Model.Parsing;

import com.mapofdenmark.Model.Elements.Address;
import com.mapofdenmark.Model.Elements.Node;

import java.util.LinkedList;
import java.util.List;

/**
 * Hash-based storage for Node instances, resolving collisions via separate chaining.
 * <p>
 * Provides efficient insertion, lookup by node ID, and bulk purging of stored nodes while
 * collecting associated Address data.
 * </p>
 */
public class NodeStorage {
    private Node[] table;
    private int size;
    private int numOfBuckets;

    /**
     * Initialize storage with a default bucket count of 2^22.
     */
    public NodeStorage() {
        this(22);
    }

    /**
     * Initialize storage with a bucket count of 2^capacity.
     *
     * @param capacity exponent to determine number of buckets (2^capacity)
     */
    public NodeStorage(int capacity) {
        table = new Node[1 << capacity];
        size = 0;
        numOfBuckets = table.length - 1;
    }

    /**
     * Determine the bucket index for a given node ID.
     *
     * @param id unique identifier of the node
     * @return bucket index in the range [0, numOfBuckets]
     */
    public int hashFunction(long id) {
        return Long.hashCode(id) & numOfBuckets;
    }

    /**
     * Insert a node into the storage, placing it at the front of its bucket's chain.
     *
     * @param n the Node to insert
     */
    public void addNode(Node n) {
        int tableIndex = hashFunction(n.getID());
        n.setNext(table[tableIndex]);
        table[tableIndex] = n;
        size++;
    }

    /**
     * Retrieve a node by its unique identifier.
     *
     * @param id the node ID to look up
     * @return the Node if found; otherwise null
     */
    public Node get(long id) {
        for (Node node = table[hashFunction(id)]; node != null; node = node.getNext()) {
            if(node.getID() == id) {
                return node;
            }
        }
        return null;
    }

    /**
     * Purge all stored nodes, clearing internal references.
     * Collects any Address objects produced during node purging.
     *
     * @return list of Address instances gathered while purging nodes
     */
    public List<Address> purgeReferences() {
        List<Address> addresses = new LinkedList<>();
        for (int i = 0; i < table.length; i++) {
            if(table[i] != null) {
                table[i].purgeReferences(addresses);
            }
            table[i] = null;
        }
        table = null;
        return addresses;
    }



}
