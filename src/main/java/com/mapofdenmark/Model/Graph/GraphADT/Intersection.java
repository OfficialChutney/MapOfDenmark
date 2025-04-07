package com.mapofdenmark.Model.Graph.GraphADT;
import com.mapofdenmark.Model.Parsing.Node;

public class Intersection {
    private Node node;
    private float lon;
    private float lat;

    public Intersection(Node node) {
        this.node = node;
        lon = node.getLon();
        lat = node.getLat();
    }

    public int getId() {
        String temp = "" + node.getId();
        int i = Integer.parseInt(temp);
        return i;
    }
}
