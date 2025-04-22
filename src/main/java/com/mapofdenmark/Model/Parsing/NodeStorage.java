package com.mapofdenmark.Model.Parsing;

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

    public void addNode(long id, float lon, float lat) {
        int tableIndex = hashFunction(id);
        table[tableIndex] = new Node(id, lon, lat, table[tableIndex]);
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

    public void purgeReferences() {
        for (int i = 0; i < table.length; i++) {
            if(table[i] != null) {
                table[i].purgeReferences();
            }
            table[i] = null;
        }
        table = null;
    }



}
