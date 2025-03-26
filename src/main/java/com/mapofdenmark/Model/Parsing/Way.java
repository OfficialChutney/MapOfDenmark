package com.mapofdenmark.Model.Parsing;

import com.mapofdenmark.Model.KDTree.KDItem;

import java.awt.geom.Point2D;
import java.util.Arrays;
import java.util.List;

public class Way implements KDItem {
    private Point2D.Float[] nodes;
    private long id;
    private String name;

    public Way(long id) {
        this.id = id;
        nodes = null;
        name = null;
    }


    public void setName(String name) {
        this.name = name;
    }

    public void addNodes(List<Point2D.Float> nodeList) {
        if(nodeList.isEmpty()) {
            return;
        }
        addNodes(nodeList.toArray(new Point2D.Float[nodeList.size()]));
    }

    public void addNodes(Point2D.Float[] nodeArray) {
        if(nodeArray == null) return;

        if(nodes == null) {
            nodes = nodeArray;
        }
    }

    @Override
    public long getID() {
        return id;
    }

    public String getName() {
        return name;
    }

    @Override
    public Point2D.Float[] getNodes() {
        return nodes;
    }

    @Override
    public String toString() {
        return "Way{" +
                "nodes=" + Arrays.toString(nodes) +
                ", id=" + id +
                ", name='" + name + '\'' +
                '}';
    }

    @Override
    public Point2D.Float getFirstNode() {
        if(nodes != null) {
            return nodes[0];
        }
        return null;
    }

    @Override
    public int numOfNodes() {
        if(nodes == null) {
            throw new RuntimeException("This way is null: " + id);
        }
        return nodes.length;
    }
}
