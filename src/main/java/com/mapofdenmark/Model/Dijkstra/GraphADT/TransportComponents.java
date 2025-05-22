package com.mapofdenmark.Model.Dijkstra.GraphADT;

import com.mapofdenmark.Model.Dijkstra.TransportOption;

import java.io.Serial;
import java.io.Serializable;
/**
 * Tells you which intersections are connected on the map for a chosen way of getting around.
 * <p>
 * It figures out reachability twice: once with all allowed roads, and once skipping private roads.
 * </p>
 */
public class TransportComponents implements Serializable {
    @Serial
    private static final long serialVersionUID = 3289472893742938743L;

    private final int[] compId;
    private final int[] compIdNoPrivateRoads;

    /**
     * Work out which spots connect for a mode of travel.
     * <p>
     * First it links up all places you can reach using that mode.
     * Then it links up only using non-private roads for the same mode.
     * </p>
     *
     * @param G    the road network
     * @param mode how you want to travel (CAR, BIKE, or WALK)
     */
    public TransportComponents(Graph G, TransportOption mode) {
        UnionFind uf = new UnionFind(G.V());
        for (Road r : G.edges()) {
            if (mode == TransportOption.BIKE ? r.isBike() : mode == TransportOption.WALK ? r.isWalk() : r.isCar()) {
                uf.union(r.from(), r.to());
            }
        }
        compId = new int[G.V()];
        for (int v = 0; v < G.V(); v++) {
            compId[v] = uf.find(v);
        }

        uf = new UnionFind(G.V());
        for (Road r : G.edges()) {
            if (mode == TransportOption.BIKE ? r.isBike() : mode == TransportOption.WALK ? r.isWalk() : r.isCar()) {
                if (!r.isPrivateRoad()) {
                    uf.union(r.from(), r.to());
                }
            }
        }
        compIdNoPrivateRoads = new int[G.V()];
        for (int v = 0; v < G.V(); v++) {
            compIdNoPrivateRoads[v] = uf.find(v);
        }
    }
    /**
     * See if two intersections connect when private roads are allowed.
     *
     * @param u first intersection index
     * @param v second intersection index
     * @return true if you can travel from u to v even using private roads
     */
    public boolean connected(int u, int v, boolean includePrivateRoads) {
        return includePrivateRoads ? compId[u] == compId[v] : compIdNoPrivateRoads[u] == compIdNoPrivateRoads[v];
    }

}