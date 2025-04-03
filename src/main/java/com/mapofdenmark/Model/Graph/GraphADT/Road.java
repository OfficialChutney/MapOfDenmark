package com.mapofdenmark.Model.Graph.GraphADT;

import com.mapofdenmark.Model.Parsing.Way;
import com.mapofdenmark.Model.Parsing.Node;

public class Road extends Way implements Comparable<Road> {
    private Node v, w;
    private final double weight;

    public Road(Long id, Node v, Node w, double weight) {
        super(id);
        this.v = v;
        this.w = w;
        this.weight = weight;
    }

    public Node from() {
        return v;
    }

    public Node to() {
        return w;
    }

    public double getWeight() {
        return weight;
    }

    @Override
    public int compareTo(Road o) {
        return 0;
    }
}
