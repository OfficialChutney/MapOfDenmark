package com.mapofdenmark.Model.Graph.GraphADT;

import com.mapofdenmark.Model.Parsing.Way;
import com.mapofdenmark.Model.Parsing.Node;

import java.awt.geom.Point2D;

public class Road extends Way implements Comparable<Road> {
    private Point2D.Float v, w;
    private final double weight;

    public Road(Long id, Point2D.Float v, Point2D.Float w, double weight) {
        super(id);
        this.v = v;
        this.w = w;
        this.weight = weight;
    }

    public Point2D.Float from() {
        return v;
    }

    public Point2D.Float to() {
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
