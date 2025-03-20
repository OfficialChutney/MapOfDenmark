package com.mapofdenmark.Model.Graph;

import com.mapofdenmark.Model.Elements.Node;
import com.mapofdenmark.Model.Graph.GraphADT.Bag;
import com.mapofdenmark.Model.Graph.GraphADT.Graph;
import com.mapofdenmark.Model.Graph.GraphADT.Road;

import java.util.PriorityQueue;

public class Pathfinder {
    private Road[] roads;
    private double[] distTo;
    private PriorityQueue<Node> pq;

    public Pathfinder(Graph graph, Node n) {
        int s = graph.idToSubId(n.getId()); //Needs to be fixed, currently always returns 0
        roads = new Road[graph.V()];
        distTo = new double[graph.V()];
        pq = new PriorityQueue<Node>(graph.V());

        for (int j = 0; j < graph.V(); j++) {
            distTo[j] = Double.POSITIVE_INFINITY;
        }
        distTo[s] = 0.0;

        pq.add(n);

        while (!pq.isEmpty()) {
            relax(graph, pq.poll());
        }
    }

    private void relax(Graph graph, Node n) {
        int s = graph.idToSubId(n.getId());

        for (Road road : graph.adj(s)) {
            int v = graph.idToSubId(road.getId());
            if (distTo[v] > distTo[s] + road.getWeight()) {
                distTo[v] = distTo[s] + road.getWeight();
                roads[v] = road;
                if (pq.contains(n)) {

                    //need to fix some stuff regarding pq and nodes (specifically the distTo)

                }
                pq.add(n);
            }
        }
    }
}
