package com.mapofdenmark.Model.Parsing;

import com.mapofdenmark.Model.Elements.Address;

import java.util.LinkedList;
import java.util.List;

public class NodeStorage {
    private Node[] table;
    private int size;
    private int numOfBuckets;


    public NodeStorage() {
        this(22);
    }

    public NodeStorage(int capacity) {
        table = new Node[1 << capacity];
        size = 0;
        numOfBuckets = table.length - 1;
    }

    public int hashFunction(long id) {
        return Long.hashCode(id) & numOfBuckets;
    }

    public void addNode(Node n) {
        int tableIndex = hashFunction(n.getID());
        n.setNext(table[tableIndex]);
        table[tableIndex] = n;
        size++;
    }

    public Node get(long id) {
        for (Node node = table[hashFunction(id)]; node != null; node = node.getNext()) {
            if(node.getID() == id) {
                return node;
            }
        }
        return null;
    }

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
