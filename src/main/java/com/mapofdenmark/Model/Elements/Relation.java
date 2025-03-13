package com.mapofdenmark.Model.Elements;

import com.mapofdenmark.Model.ADT.IntHashMap;

import java.util.HashMap;

public class Relation extends Element {
    private IntHashMap<String> ways;
    private IntHashMap<String> nodes;


    public Relation(int id, int version, HashMap<String, String> tags) {
        super(id, version, tags);
        this.ways = new IntHashMap<>(16);
        this.nodes = new IntHashMap<>(16);
    }
}
