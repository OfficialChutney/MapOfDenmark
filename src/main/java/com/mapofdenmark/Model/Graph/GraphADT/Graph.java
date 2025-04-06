package com.mapofdenmark.Model.Graph.GraphADT;

import java.awt.geom.Point2D;
import java.util.HashMap;

public class Graph{
    private final int V;
    private int E;
    private Bag<Point2D.Float>[] adj;

    public Graph(int V){
        this.V = V; this.E = 0;
        adj = (Bag<Point2D.Float>[]) new Bag[V];
        for(int v=0; v<V; v++){
            adj[v] = new Bag<Point2D.Float>();
        }
    }

    public void addEdge(Road r){

    }

    public Bag<Point2D.Float> adj(int v){
        return adj[v];
    }

    public int V(){ return V; }
    public int E(){ return E; }
}