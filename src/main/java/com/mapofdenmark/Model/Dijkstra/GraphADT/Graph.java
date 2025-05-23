package com.mapofdenmark.Model.Dijkstra.GraphADT;

import com.mapofdenmark.Model.Dijkstra.TransportOption;
import com.mapofdenmark.Model.KDTree.KDNode;
import com.mapofdenmark.Model.KDTree.KDTree;
import com.mapofdenmark.Model.Elements.Restriction;

import java.awt.geom.Point2D;
import java.io.Serial;
import java.io.Serializable;
import java.util.*;

/**
 * Represents a directed graph of roads between vertices, supporting edge insertion,
 * adjacency queries, reverse adjacency, and nearest-highway lookup via a KD-tree.
 * <p>
 * Vertices are implicitly numbered from 0 upward as edges are added. Each road
 * is a directed edge; a reverse edge is stored internally for reverse traversal.
 * A KD-tree of selected highways may be built for fast nearest-neighbor queries by geographic location.
 * </p>
 */
public class Graph implements Serializable {
    @Serial
    private static final long serialVersionUID = -7619498373245093524L;

    private int V; // Number of vertices
    private int E; // Number of edges
    private List<Bag<Road>> adj, adjBack;
    private KDTree<Road> highways;
    private TransportComponents bikeComponent;
    private TransportComponents carComponent;
    private TransportComponents walkComponent;
    private Map<Integer, List<Restriction>> restrictionMap;
    private float[][] landmarkToNodeCar;
    private float[][] nodeToLandmarkCar;
    private float[][] landmarkToNodeBike;
    private float[][] nodeToLandmarkBike;
    private int numOfLandmarks;

    /**
     * Initializes an empty graph with no vertices or edges.
     */
    public Graph() {
        this.V = 0;
        this.E = 0;
        adj = new ArrayList<>();
        adjBack = new ArrayList<>();
    }

    /**
     * Ensures that vertex <code>v</code> exists in the adjacency lists, expanding
     * the internal structures as necessary.
     *
     * @param v the vertex index to ensure exists (non-negative)
     * Worst-case runtime: O(V)
     */
    private void ensureVertexExists(int v) {
        while (v >= adj.size()) {
            adj.add(new Bag<>());
            adjBack.add(new Bag<>());
            V++;
        }
    }

    public void setLandMarks(float[][] landmarkToNodeCar, float[][] nodeToLandmarkCar, float[][] landmarkToNodeBike, float[][] nodeToLandmarkBike, int numOfLandmarks) {
        this.landmarkToNodeCar = landmarkToNodeCar;
        this.nodeToLandmarkCar = nodeToLandmarkCar;
        this.landmarkToNodeBike = landmarkToNodeBike;
        this.nodeToLandmarkBike = nodeToLandmarkBike;
        this.numOfLandmarks = numOfLandmarks;
    }

    public float[][] getLandmarkToNode(TransportOption tro) {

        if(tro == null) {
            tro = TransportOption.CAR;
        }

        if (tro == TransportOption.CAR) {
            return landmarkToNodeCar;
        } else {
            return landmarkToNodeBike;
        }

    }

    public float[][] getNodeToLandmark(TransportOption tro) {

        if(tro == null) {
            tro = TransportOption.CAR;
        }

        if (tro == TransportOption.CAR) {
            return nodeToLandmarkCar;
        } else {
            return nodeToLandmarkBike;
        }


    }

    public boolean isAnyLandmarks() {

        return !(landmarkToNodeCar == null || (nodeToLandmarkCar == null) || landmarkToNodeBike == null || nodeToLandmarkBike == null);
    }

    /**
     * Adds a directed edge (road) to the graph, from {@code e.from()} to {@code e.to()}.
     * Also records the reverse edge for backward adjacency queries.
     *
     * @param e the Road object representing a directed edge
     * Worst-case runtime: O(V)
     */
    public void addEdge(Road e) {
        int v = e.from();
        int w = e.to();

        ensureVertexExists(v);
        ensureVertexExists(w);

        adj.get(v).add(e);
        addReverseEdge(e);
        E++;
    }

    /**
     * Internally adds the reverse of the given edge to the reverse-adjacency list.
     * This supports efficient backward graph traversals.
     *
     * @param e the Road whose reverse edge is to be recorded
     */
    public void addReverseEdge(Road e) {
        int v = e.to();
        int w = e.from();
        ensureVertexExists(v);
        ensureVertexExists(w);
        adjBack.get(v).add(e);
    }

    /**
     * Returns an iterable of all outgoing roads from vertex {@code v}.
     *
     * @param v the vertex whose outgoing edges are requested
     * @return iterable over Road instances leaving <code>v</code>
     * @throws IllegalArgumentException if <code>v</code> is out of range
     * Worst-case runtime: O(1)
     */
    public Iterable<Road> adj(int v) {
        if (v < 0 || v >= adj.size()) {
            throw new IllegalArgumentException("vertex " + v + " does not exist");
        }
        return adj.get(v);
    }

    /**
     * Returns an iterable of all incoming roads to vertex {@code v}.
     *
     * @param v the vertex whose incoming edges are requested
     * @return iterable over Road instances entering <code>v</code>
     * @throws IllegalArgumentException if <code>v</code> is out of range
     * Worst-case runtime: O(1)
     */
    public Iterable<Road> adjBack(int v) {
        if (v < 0 || v >= adjBack.size()) {
            throw new IllegalArgumentException("vertex " + v + " does not exist");
        }
        return adjBack.get(v);
    }

    /**
     * Returns an iterable over all directed edges in the graph.
     * <p>
     * Note: Each forward edge appears exactly once; reverse edges are not included.
     * </p>
     *
     * @return iterable over all Road edges
     *
     * Worst-case runtime: O(E)
     */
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

    /**
     * Sets the collection of roads to be indexed in a KD-tree for nearest-highway queries.
     * <p>
     * Builds a KD-tree over the given list of highways with the specified bucket size.
     * </p>
     *
     * @param highways list of Road objects to index spatially
     */
    public void setTree(List<Road> highways) {
        this.highways = new KDNode<>(highways, 1000);
    }

    /**
     * Finds the nearest highway road segment to the given geographic point.
     *
     * @param address the query point (latitude/longitude)
     * @return the Road instance nearest to <code>address</code>
     * Worst-case runtime: O(N)
     */
    public Road getRoad(Point2D.Float address, TransportOption option) {
        return highways.nearest(address, option);
    }

    public Road getNearestRoad(Point2D.Float queryPoint) {
        return highways.nearest(queryPoint, false);
    }
    // Worst-case runtime: O(N)

    /**
     * Converts the internal KD-tree nodes to coordinate representations for visualization.
     *
     * @implNote Delegates to KDTree.nodesToCoords(true).
     * Worst-case runtime: O(N)
     */
    public void nodesToCoords() {
        highways.nodesToCoords(true);
    }

    public void createComponents() {
        bikeComponent = new TransportComponents(this, TransportOption.BIKE);
        carComponent = new TransportComponents(this, TransportOption.CAR);
        walkComponent = new TransportComponents(this, TransportOption.WALK);
    }
    // Worst-case runtime: O(V + E)

    public boolean connected(int v, int u, TransportOption option, boolean includePrivate) {
        switch (option) {
            case WALK -> {
                if(walkComponent != null) {
                    return walkComponent.connected(v, u, includePrivate);
                } else {
                    return true;
                }
            }
            case BIKE -> {
                if(bikeComponent != null) {
                    return bikeComponent.connected(v, u, includePrivate);
                } else {
                    return true;
                }
            }
            default -> {
                if(carComponent != null) {
                    return carComponent.connected(v, u, includePrivate);
                } else {
                    return true;
                }
            }
        }
    }
    // Worst-case runtime: O(1)

    public void setRestrictionMap(Map<Integer, List<Restriction>> restrictionMap) {
        this.restrictionMap = restrictionMap;
    }

    public Map<Integer, List<Restriction>> getRestrictionMap() {
        return restrictionMap;
    }

    public int getNumOfLandmarks() {
        return numOfLandmarks;
    }


}
