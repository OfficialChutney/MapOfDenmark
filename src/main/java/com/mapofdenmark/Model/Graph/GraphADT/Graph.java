package com.mapofdenmark.Model.Graph.GraphADT;

import com.mapofdenmark.Model.KDTree.KDNode;
import com.mapofdenmark.Model.KDTree.KDTree;
import com.mapofdenmark.Model.Parsing.Way;

import java.util.HashMap;
import java.util.List;

public class Graph{
    private final int V;
    private int E;
    private Bag<Road>[] adj;
    private KDTree<Way> highways;

    public Graph(int V, List<Way> highways){
        this.highways = new KDNode<>(highways);

        this.V = V; this.E = 0;
        adj = (Bag<Road>[]) new Bag[V];
        for(int v=0; v<V; v++){
            adj[v] = new Bag<Road>();
        }
    }

    public void addEdge(Road r){
        int i = r.from().getId();
        adj[i].add(r);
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

    public int V(){ return V; }

    public int E(){ return E; }
}