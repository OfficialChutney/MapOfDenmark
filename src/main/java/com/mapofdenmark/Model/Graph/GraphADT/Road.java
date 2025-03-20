package com.mapofdenmark.Model.Graph.GraphADT;

import com.mapofdenmark.Model.Elements.Element;

import java.util.HashMap;

public class Road extends Element {
    private double weight;

    public Road(long id, HashMap<String, String> tags) {
        super(id, tags);
    }

    public double getWeight() {
        return weight;
    }
}
