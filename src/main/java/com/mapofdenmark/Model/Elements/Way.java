package com.mapofdenmark.Model.Elements;

import com.mapofdenmark.Model.ADT.IntHashMap;

import java.util.HashMap;

public class Way extends Element {
    private IntHashMap<Node> nodes;

    public Way(int id, int version, HashMap<String, String> tags) {
        super(id, version, tags);
        nodes = new IntHashMap<>(16);
    }

    public IntHashMap<Node> getNodes() {
        return nodes;
    }
}
