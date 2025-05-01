package com.mapofdenmark.Model.Graph.GraphADT;

import com.mapofdenmark.Model.DistanceUtil;
import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.Parsing.Node;
import com.mapofdenmark.Model.Parsing.Way;

import java.awt.geom.Point2D;
import java.io.Serial;
import java.io.Serializable;
import java.util.Arrays;
import java.util.List;

public class Road extends Way implements Comparable<Road>, Serializable {
    @Serial
    private static final long serialVersionUID = -1055420249596322166L;

    private int v, w;
    private RoadTagInfo roadTagInfo;
    private double length;
    private double weight;


    public Road (long id, RoadTagInfo roadTagInfo, List<Node> nodes, byte[] name) {
        super(id);
        v = -1;
        w = -1;
        this.name = name;
        this.nodes = nodes;
        this.roadTagInfo = roadTagInfo;
        length = DistanceUtil.distance(nodes);
        weight = length / getMaxSpeed();
        for (Node node : nodes) {
            bound.setLon(node.x);
            bound.setLat(node.y);
        }

        this.roadTagInfo = roadTagInfo;
    }

    public Road (long id, float[] coords) {
        super(id);
        this.coords = coords;
    }

    public int from() {
        return v;
    }

    public int to() {
        return w;
    }

    public double weight() {
        return weight;
    }

    public boolean isForward() {
        return roadTagInfo.isForward();
    }

    public boolean isBackward() {
        return roadTagInfo.isBackward();
    }

    public boolean isCar() {
        return roadTagInfo.isCar();
    }

    public boolean isBike() {
        return roadTagInfo.isBike();
    }

    public boolean isWalk() {
        return roadTagInfo.isWalk();
    }

    public double getLength() {
        return length;
    }


    public int getMaxSpeed() {
        return roadTagInfo.getMaxSpeed();
    }

    public void setFrom(int from) {
        v = from;
    }

    public void setTo(int to) {
        w = to;
    }

    public RoadTagInfo getRoadTagInfo() {
        return roadTagInfo;
    }

    @Override
    public int compareTo(Road o) {
        return Double.compare(weight(), o.weight());
    }

    @Override
    public String toString() {
        return super.toString();
    }
}
