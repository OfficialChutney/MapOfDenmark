package com.mapofdenmark.Model.Graph.GraphADT;

import java.util.HashMap;

public class Graph{
    private final int V;
    private int E;
    private Bag<Road>[] adj;

    public Graph(int V){
        this.V = V; this.E = 0;
        adj = (Bag<Road>[]) new Bag[V];
        for(int v=0; v<V; v++){
            adj[v] = new Bag<Road>();
        }
    }

    public int V(){ return V; }
    public int E(){ return E; }

    public void addEdge(Road r1, Road r2){
        int v = idToSubId(r1.getId());

        //Add check for oneWayRoad

        adj[v].add(r2);
        E++;
    }

    public Iterable<Road> roads (){
        Bag<Road> bag = new Bag<Road>();
        for(int v = 0; v < V; v++){
            for(Road r : adj[v]){
                bag.add(r);
            }
        }
        return bag;
    }

    public Bag<Road> adj(int v){
        return adj[v];
    }

    public int idToSubId(long l) {

        //ram long through HashMap, and return that.

        return 0;
    }
}

