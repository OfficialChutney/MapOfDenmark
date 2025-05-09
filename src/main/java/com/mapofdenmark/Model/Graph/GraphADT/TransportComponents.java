package com.mapofdenmark.Model.Graph.GraphADT;

import com.mapofdenmark.Model.Graph.TransportOption;

import java.io.Serial;
import java.io.Serializable;

public class TransportComponents implements Serializable {
    @Serial
    private static final long serialVersionUID = 3289472893742938743L;

    private final int[] compId;

    public TransportComponents(Graph G, TransportOption mode) {
        UnionFind uf = new UnionFind(G.V());
        for (Road r : G.edges()) {
            if (mode == TransportOption.BIKE ? r.isBike() : mode == TransportOption.WALK ? r.isWalk() : r.isCar()) {
                uf.union(r.from(), r.to());
            }
        }
        compId = new int[G.V()];
        for (int v = 0; v < G.V(); v++)
            compId[v] = uf.find(v);
    }

    public boolean connected(int u, int v) {
        return compId[u] == compId[v];
    }
}