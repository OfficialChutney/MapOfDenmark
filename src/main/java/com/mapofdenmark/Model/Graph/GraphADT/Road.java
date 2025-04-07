package com.mapofdenmark.Model.Graph.GraphADT;

import com.mapofdenmark.Model.Parsing.Way;
import com.mapofdenmark.Model.Parsing.Node;

import java.awt.geom.Point2D;

public class Road implements Comparable<Road> {
    private Intersection v, w;
    private final double weight;
    private boolean car, bike, walk;

    public Road(Intersection v, Intersection w, double weight) {
        this.v = v;
        this.w = w;
        this.weight = weight;

        //Add method to see if road is walkable/driveable
        car = true;
        bike = true;
        walk = true;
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
