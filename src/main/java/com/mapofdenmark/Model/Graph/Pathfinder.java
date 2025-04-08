package com.mapofdenmark.Model.Graph;

import com.mapofdenmark.Model.ADT.OurMinPQ;
import com.mapofdenmark.Model.Graph.GraphADT.Graph;
import com.mapofdenmark.Model.Graph.GraphADT.Intersection;
import com.mapofdenmark.Model.Graph.GraphADT.Road;
import com.mapofdenmark.Model.KDTree.KDTree;
import com.mapofdenmark.Model.Parsing.Way;

import java.awt.geom.Point2D;
import java.util.PriorityQueue;

public class Pathfinder {
    private Road[] roadTo;
    private double[] distTo;
    private OurMinPQ<Double> pq;

    public Pathfinder(Graph graph, int s) {
        roadTo = new Road[graph.V()];
        distTo = new double[graph.V()];
        pq = new OurMinPQ<Double>(graph.V());

        for (int i = 0; i < graph.V(); i++) distTo[i] = Double.POSITIVE_INFINITY;

        distTo[s] = 0.0;

        pq.insert(s, 0.0);
        while (!pq.isEmpty()) {
            relax(graph, pq.delMin());
        }
    }

    private void relax(Graph graph, int i) {
        for (Road road : graph.adj(i)) {
            int w = road.to().getId();
            if (distTo[w] > distTo[i] + road.getWeight()) {
                distTo[w] = distTo[i] + road.getWeight();
                roadTo[w] = road;
                if (pq.contains(w)) pq.change(w, distTo[w]);
                else                pq.insert(w, distTo[w]);
            }
        }
    }
}