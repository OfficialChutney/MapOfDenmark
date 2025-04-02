package com.mapofdenmark.Model.Graph.GraphADT;

import com.mapofdenmark.Model.Parsing.Way;

public class Road extends Way {
    private final Road v, w;
    private final double weight;

    public Road(Long id, Road v, Road w, double weight) {
        super(id);
        this.v = v;
        this.w = w;
        this.weight = weight;
    }

    public Road from() {
        return v;
    }

    public Road to() {
        return w;
    }

    public double getWeight() {
        return weight;
    }
}
