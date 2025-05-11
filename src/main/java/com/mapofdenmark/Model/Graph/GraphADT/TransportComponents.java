package com.mapofdenmark.Model.Graph.GraphADT;

import com.mapofdenmark.Model.Graph.TransportOption;

import java.io.Serial;
import java.io.Serializable;

public class TransportComponents implements Serializable {
    @Serial
    private static final long serialVersionUID = 3289472893742938743L;

    private final int[] compIdNonPrivate;
    private final int[] compIdPrivate;

    public TransportComponents(Graph G, TransportOption mode) {
        UnionFind uf = new UnionFind(G.V());
        for (Road r : G.edges()) {
            if (mode == TransportOption.BIKE ? r.isBike() : mode == TransportOption.WALK ? r.isWalk() : r.isCar()) {
                uf.union(r.from(), r.to());
            }
        }
        compIdNonPrivate = new int[G.V()];
        for (int v = 0; v < G.V(); v++) {
            compIdNonPrivate[v] = uf.find(v);
        }

        uf = new UnionFind(G.V());
        for (Road r : G.edges()) {
            if (mode == TransportOption.BIKE ? r.isBike() : mode == TransportOption.WALK ? r.isWalk() : r.isCar()) {
                if (!r.isPrivateRoad()) {
                    uf.union(r.from(), r.to());
                }
            }
        }
        compIdPrivate = new int[G.V()];
        for (int v = 0; v < G.V(); v++) {
            compIdPrivate[v] = uf.find(v);
        }
    }

    public boolean connectedNonPrivate(int u, int v) {
        return compIdNonPrivate[u] == compIdNonPrivate[v];
    }

    public boolean connectedWithPrivate(int u, int v) {
        return compIdPrivate[u] == compIdPrivate[v];
    }
}