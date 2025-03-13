package com.mapofdenmark.Model.Elements;

import com.mapofdenmark.Model.ADT.IntHashMap;

public class ElementWrapper {

    private IntHashMap<Node> nodes;
    private IntHashMap<Way> ways;
    private IntHashMap<Relation> relations;

    public ElementWrapper(IntHashMap<Node> nodes, IntHashMap<Way> ways, IntHashMap<Relation> relations) {
        this.nodes = nodes;
        this.ways = ways;
        this.relations = relations;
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
}
