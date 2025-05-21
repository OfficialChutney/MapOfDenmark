package com.mapofdenmark.Model.Graph.GraphADT;

import com.mapofdenmark.Model.Graph.TransportOption;
import com.mapofdenmark.Model.KDTree.KDNode;
import com.mapofdenmark.Model.KDTree.KDTree;
import com.mapofdenmark.Model.Parsing.Restriction;

import java.awt.geom.Point2D;
import java.io.Serial;
import java.io.Serializable;
import java.util.*;

/**
 * A directed road network supporting fast lookups and spatial queries.
 * <p>
 * Manages vertices and directed edges (roads), tracks reverse connections for easy backtracking,
 * and can build a KD-tree over selected highways for nearest-neighbor searches.
 * </p>
 */
public class Graph implements Serializable {
    @Serial
    private static final long serialVersionUID = -7619498373245093524L;

    private int V; // count of vertices
    private int E; // count of directed edges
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
     * Start with an empty graph: no vertices, no roads.
     */
    public Graph() {
        this.V = 0;
        this.E = 0;
        adj = new ArrayList<>();
        adjBack = new ArrayList<>();
    }

    /**
     * Guarantee that a vertex exists by extending the adjacency lists.
     * <p>
     * If the index is beyond the current size, new empty bags are added
     * until it fits, and the vertex count is updated.
     * </p>
     *
     * @param v a non-negative vertex index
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

    /**
     * Provide matrix from landmarks to nodes for the given mode.
     *
     * @param tro transport mode
     * @return 2D cost table [landmark][node]
     */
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

    /**
     * Provide matrix from nodes to landmarks for the given mode.
     *
     * @param tro transport mode
     * @return 2D cost table [node][landmark]
     */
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
     * Add a one-way road to the network, storing a reverse link as well.
     *
     * @param e directed edge from e.from() to e.to()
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
     * Internally record the reverse of a directed road for backward traversal.
     *
     * @param e the edge whose reverse is to be added
     */
    public void addReverseEdge(Road e) {
        int v = e.to();
        int w = e.from();
        ensureVertexExists(v);
        ensureVertexExists(w);
        adjBack.get(v).add(e);
    }

    /**
     * All roads leaving a given intersection.
     *
     * @param v vertex index
     * @return iterable of outgoing roads
     * @throws IllegalArgumentException if v is out of range
     */
    public Iterable<Road> adj(int v) {
        if (v < 0 || v >= adj.size()) {
            throw new IllegalArgumentException("vertex " + v + " does not exist");
        }
        return adj.get(v);
    }

    /**
     * All roads entering a given intersection.
     *
     * @param v vertex index
     * @return iterable of incoming roads
     * @throws IllegalArgumentException if v is out of range
     */
    public Iterable<Road> adjBack(int v) {
        if (v < 0 || v >= adjBack.size()) {
            throw new IllegalArgumentException("vertex " + v + " does not exist");
        }
        return adjBack.get(v);
    }

    /**
     * Every directed road in the network (forward edges only).
     *
     * @return iterable over all roads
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

    /**
     * @return current vertex count
     */
    public int V() {
        return V;
    }

    /**
     * @return current directed edge count
     */
    public int E() {
        return E;
    }

    /**
     * Build a KD-tree on a list of highways for fast nearest-road queries.
     *
     * @param highways list of Road objects considered highways
     */
    public void setTree(List<Road> highways) {
        this.highways = new KDNode<>(highways, 1000);
    }

    /**
     * Find the closest highway segment to a point for a given mode.
     *
     * @param address geographic location
     * @param option transport mode (influences search cost)
     * @return nearest Road
     */
    public Road getRoad(Point2D.Float address, TransportOption option) {
        return highways.nearest(address, option);
    }

    /**
     * Simple nearest-road lookup ignoring transport mode.
     *
     * @param queryPoint geographic location
     * @return nearest Road
     */
    public Road getNearestRoad(Point2D.Float queryPoint) {
        return highways.nearest(queryPoint, false);
    }

    /**
     * Convert KD-tree node structure into flat coordinate lists,
     * useful for rendering or export.
     */
    public void nodesToCoords() {
        highways.nodesToCoords(true);
    }

    public void createComponents() {
        bikeComponent = new TransportComponents(this, TransportOption.BIKE);
        carComponent = new TransportComponents(this, TransportOption.CAR);
        walkComponent = new TransportComponents(this, TransportOption.WALK);
    }

    /**
     * Check if two vertices connect ignoring private roads.
     *
     * @param v      start vertex
     * @param u      end vertex
     * @param option transport mode
     * @return true if there is a non-private path
     */
    public boolean connectedNonPrivate(int v, int u, TransportOption option) {
        switch (option) {
            case WALK -> {
                return walkComponent.connectedNonPrivate(v, u);
            }
            case BIKE -> {
                return bikeComponent.connectedNonPrivate(v, u);
            }
            default -> {
                return carComponent.connectedNonPrivate(v, u);
            }
        }
    }

    /**
     * Check connectivity allowing private roads.
     *
     * @param v      start vertex
     * @param u      end vertex
     * @param option transport mode
     * @return true if connected including private segments
     */
    public boolean connectedPrivate(int v, int u, TransportOption option) {
        switch (option) {
            case WALK -> {
                return walkComponent.connectedWithPrivate(v, u);
            }
            case BIKE -> {
                return bikeComponent.connectedWithPrivate(v, u);
            }
            default -> {
                return carComponent.connectedWithPrivate(v, u);
            }
        }
    }

    /**
     * Store turn restrictions for intersections.
     *
     * @param restrictionMap mapping from vertex to list of restrictions
     */
    public void setRestrictionMap(Map<Integer, List<Restriction>> restrictionMap) {
        this.restrictionMap = restrictionMap;
    }

    /**
     * Access the stored turn restrictions.
     *
     * @return map of restrictions by intersection
     */
    public Map<Integer, List<Restriction>> getRestrictionMap() {
        return restrictionMap;
    }

    public int getNumOfLandmarks() {
        return numOfLandmarks;
    }


}
