package com.mapofdenmark.Model.Graph;

import com.mapofdenmark.Model.ADT.OurPQ;
import com.mapofdenmark.Model.Graph.GraphADT.Graph;
import com.mapofdenmark.Model.Graph.GraphADT.Road;

import java.util.PriorityQueue;

public class Pathfinder {
    private Road[] roads;
    private double[] distTo;
    private OurPQ<Road> pq;

    public Pathfinder(Graph graph, Road road) {
        roads = new Road[graph.V()];
        distTo = new double[graph.V()];
        pq = new OurPQ<Road>(graph.V());

        for (int i = 0; i < graph.V(); i++) {
            distTo[i] = Double.POSITIVE_INFINITY;
        }

        distTo[road] = 0.0;

        pq.add(road, 0.0);
        while (!pq.isEmpty()) {
            int v = pq.poll();
            for (Road road : graph.adj(v)) {
                relax(road);
            }
        }
    }

    private void relax(Road road) {
        int v = road.from(), w = road.to();
        if (distTo[v] > distTo[w] + road.weight()) {
            distTo[w] = distTo[v] + road.weight();
            if (pq.contains(w)) {

            }
        }
    }
}