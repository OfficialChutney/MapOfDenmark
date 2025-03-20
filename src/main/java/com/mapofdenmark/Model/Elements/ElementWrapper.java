package com.mapofdenmark.Model.Elements;

import com.mapofdenmark.Model.ADT.IntHashMap;

import java.util.ArrayList;

public class ElementWrapper {

    private final IntHashMap<Node> nodes;
    private final IntHashMap<Way> ways;
    private final IntHashMap<Relation> relations;
    private final ArrayList<Way> roads;
    private final ArrayList<AddressNode> addressNodes;
    private final Bound bound;


    public ElementWrapper(Bound bound, IntHashMap<Node> nodes, IntHashMap<Way> ways, IntHashMap<Relation> relations, ArrayList<Way> roads, ArrayList<AddressNode> addressNodes) {
        this.nodes = nodes;
        this.ways = ways;
        this.relations = relations;
        this.roads = roads;
        this.addressNodes = addressNodes;
        this.bound = bound;
    }

    public IntHashMap<Node> getNodes() {
        return nodes;
    }

    public IntHashMap<Way> getWays() {
        return ways;
    }

    public IntHashMap<Relation> getRelations() {
        return relations;
    }

    public ArrayList<Way> getRoads() {
        return roads;
    }

    public ArrayList<AddressNode> getAddressNodes() {
        return addressNodes;
    }
}
