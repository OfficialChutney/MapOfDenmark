package com.mapofdenmark.Model.Graph;

import com.mapofdenmark.Model.ADT.OurMinPQ;
import com.mapofdenmark.Model.ADT.OurMinPQ;
import com.mapofdenmark.Model.Graph.GraphADT.Graph;
import com.mapofdenmark.Model.Graph.GraphADT.Road;

import java.util.PriorityQueue;

public class Pathfinder {
    private Road[] roads;
    private double[] distTo;
    private OurMinPQ<Road> pq;

    public Pathfinder(Graph graph, Road road) {
        roads = new Road[graph.V()];
        distTo = new double[graph.V()];
        pq = new OurMinPQ<Road>(graph.V());

        for (int i = 0; i < graph.V(); i++) {
            distTo[i] = Double.POSITIVE_INFINITY;
        }

        int id = (int) road.getID();

        distTo[id] = 0.0;

        pq.insert(id, road);
        while (!pq.isEmpty()) {
            int v = pq.delMin();
            for (Road r : graph.adj(v)) {
                relax(road);
            }
        }
    }

    private void relax(Road road) {
        Road v = road.from(), w = road.to();
        int vID = (int) v.getID();
        int wID = (int) w.getID();
        if (distTo[vID] > distTo[wID] + road.getWeight()) {
            distTo[wID] = distTo[vID] + road.getWeight();
            if (pq.contains(vID)) pq.decreaseKey(wID, w);
            else pq.insert(wID, w);
        }
    }
}