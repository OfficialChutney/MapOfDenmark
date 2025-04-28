package com.mapofdenmark.Model.Graph.GraphADT;

import com.mapofdenmark.Model.KDTree.KDNode;
import com.mapofdenmark.Model.KDTree.KDTree;

import java.awt.geom.Point2D;
import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Graph implements Serializable {
    @Serial
    private static final long serialVersionUID = -7619498373245093524L;

    private int V; // Number of vertices
    private int E; // Number of edges
    private List<Bag<Road>> adj;
    private KDTree<Road> highways;

    public Graph() {
        this.V = 0;
        this.E = 0;
        adj = new ArrayList<>();
    }

    private void ensureVertexExists(int v) {
        while (v >= adj.size()) {
            adj.add(new Bag<>());
            V++;
        }
    }

    public void addEdge(Road e) {
        int v = e.from();
        int w = e.to();

        ensureVertexExists(v);
        ensureVertexExists(w);

        adj.get(v).add(e);
        E++;
    }

    public Iterable<Road> adj(int v) {
        if (v < 0 || v >= adj.size()) {
            throw new IllegalArgumentException("vertex " + v + " does not exist");
        }
        return adj.get(v);
    }

    public Iterable<Road> edges() {
        Bag<Road> list = new Bag<>();
        for (Bag<Road> edges : adj) {
            for (Road e : edges) {
                list.add(e);
            }
        }
        return list;
    }

    public int V() {
        return V;
    }

    public int E() {
        return E;
    }

    public void setTree(List<Road> highways) {
        this.highways = new KDNode<>(highways, 1000);
    }

    public Road getRoad(Point2D.Float address) {
        return highways.nearest(address);
    }

    public void nodesToCoords() {
        highways.nodesToCoords(true);
    }
}
