package com.mapofdenmark.Model;

import com.mapofdenmark.Model.ADT.IntHashMap;
import com.mapofdenmark.Model.Elements.Node;

public class Model {
    private IntHashMap<Node> nodes;

    public Model() {
         nodes = new IntHashMap<>(16);
    }

    public IntHashMap<Node> getNodes() {
        return nodes;
    }
}
