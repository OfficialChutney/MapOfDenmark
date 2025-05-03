package com.mapofdenmark.Model.Parsing;

import com.mapofdenmark.Model.Elements.Address;
import com.mapofdenmark.Model.Elements.Node;

import java.util.LinkedList;
import java.util.List;

/**
 * A hash-based storage for {@link Node} objects enabling fast lookup by node ID.
 * Uses separate chaining with linked lists to resolve hash collisions.
 */
public class NodeStorage {
    private Node[] table;
    private int size;
    private int numOfBuckets;

    /**
     * Constructs a NodeStorage with a default capacity (2^22).
     */
    public NodeStorage() {
        this(22);
    }

    /**
     * Constructs a NodeStorage with a specified capacity exponent.
     * The underlying table size will be 2^capacity.
     *
     * @param capacity the exponent for the table size (table size = 2^capacity)
     */
    public NodeStorage(int capacity) {
        table = new Node[1 << capacity];
        size = 0;
        numOfBuckets = table.length - 1;
    }

    /**
     * Computes the hash bucket index for a given node ID.
     *
     * @param id the unique identifier of the node
     * @return the index of the bucket in which the node should be stored
     */
    public int hashFunction(long id) {
        return Long.hashCode(id) & numOfBuckets;
    }

    /**
     * Adds a node to the storage, inserting it at the head of the chain
     * for the corresponding bucket.
     *
     * @param n the {@link Node} to add
     */
    public void addNode(Node n) {
        int tableIndex = hashFunction(n.getID());
        n.setNext(table[tableIndex]);
        table[tableIndex] = n;
        size++;
    }

    /**
     * Retrieves a node by its unique identifier.
     *
     * @param id the ID of the node to retrieve
     * @return the {@link Node} with the specified ID, or null if not found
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
     * Purges all stored nodes and their chained references,
     * returning any collected {@link Address} objects.
     * <p>
     * Iterates through each bucket, invokes {@code purgeReferences} on the head node,
     * and clears the table. The returned list contains addresses collected during purge.
     * </p>
     *
     * @return a list of {@link Address} objects gathered during reference purging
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
