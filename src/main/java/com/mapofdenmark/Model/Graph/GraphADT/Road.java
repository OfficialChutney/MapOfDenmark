package com.mapofdenmark.Model.Graph.GraphADT;

import com.mapofdenmark.Model.Parsing.Way;
import com.mapofdenmark.Model.Parsing.Node;

import java.awt.geom.Point2D;

public class Road extends Way implements Comparable<Road> {
    private Intersection v, w;
    private final double weight;

    public Road(Long id, Intersection v, Intersection w, double weight) {
        super(id);
        this.v = v;
        this.w = w;
        this.weight = weight;
    }

    public Intersection from() {
        return v;
    }

    public Intersection to() {
        return w;
    }

    public double getWeight() {
        return weight;
    }

    @Override
    public int compareTo(Road o) {
        if (weight < o.weight) return -1;
        if (weight > o.weight) return 1;
        return 0;
    }
}
