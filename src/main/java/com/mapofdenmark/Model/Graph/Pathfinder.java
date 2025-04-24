package com.mapofdenmark.Model.Graph;

import com.mapofdenmark.Model.Elements.Address;
import com.mapofdenmark.Model.Graph.GraphADT.Graph;
import com.mapofdenmark.Model.Graph.GraphADT.IndexMinPQ;
import com.mapofdenmark.Model.Graph.GraphADT.Road;

import java.util.Stack;

public class Pathfinder {
    private double[] distTo;          // distTo[v] = distance  of shortest s->v path
    private Road[] roadsTo;    // edgeTo[v] = last edge on shortest s->v path
    private IndexMinPQ<Double> pq;    // priority queue of vertices
    private Graph G;
    private Road roadFrom;
    private Road roadTo;

    /**
     * Computes a shortest-paths tree from the source vertex {@code s} to every other
     * vertex in the edge-weighted digraph {@code G}.
     *
     * @param G           the edge-weighted digraph
     * @param addressFromTo the source vertex
     * @throws IllegalArgumentException if an edge weight is negative
     * @throws IllegalArgumentException unless {@code 0 <= s < V}
     */
    public Pathfinder(Graph G, Address[] addressFromTo) {
        this.G = G;
        for (Road r : G.edges()) {
            if (r.weight() < 0)
                throw new IllegalArgumentException("edge " + r + " has negative weight");
        }

        roadFrom = G.getRoad(addressFromTo[0]);
        roadTo = G.getRoad(addressFromTo[1]);

        int s = roadFrom.from();

        distTo = new double[G.V()];
        roadsTo = new Road[G.V()];

        validateVertex(s);

        for (int v = 0; v < G.V(); v++)
            distTo[v] = Double.POSITIVE_INFINITY;
        distTo[s] = 0.0;

        // relax vertices in order of distance from s
        pq = new IndexMinPQ<>(G.V());
        pq.insert(s, distTo[s]);
        while (!pq.isEmpty()) {

            int v = pq.delMin();
            if(v == roadTo.to()) {
                break;
            }

            for (Road e : G.adj(v)) {
                relax(e);
            }
        }

        // check optimality conditions
        assert check(G, s);
    }

    // relax edge e and update pq if changed
    private void relax(Road r) {
        int v = r.from(), w = r.to();
        if (distTo[w] > distTo[v] + r.weight()) {
            distTo[w] = distTo[v] + r.weight();
            roadsTo[w] = r;

//            System.out.println("Relaxing road: " + r + " from: " + v + " to: " + w);
//            System.out.println("Old distTo[" + w + "] = " + distTo[w]);
//            System.out.println("New potential dist = " + (distTo[v] + r.weight()));

            if (pq.contains(w)) {
//                System.out.println("Updating priority for " + w);
                pq.decreaseKey(w, distTo[w]);
            }
            else {
//                System.out.println("Inserting " + w + " into PQ");
                pq.insert(w, distTo[w]);
            }
        }
    }

    /**
     * Returns the length of a shortest path from the source vertex {@code s} to vertex {@code v}.
     *
     * @param v the destination vertex
     * @return the length of a shortest path from the source vertex {@code s} to vertex {@code v};
     * {@code Double.POSITIVE_INFINITY} if no such path
     * @throws IllegalArgumentException unless {@code 0 <= v < V}
     */
    public double distTo(int v) {
        validateVertex(v);
        return distTo[v];
    }

    /**
     * Returns true if there is a path from the source vertex {@code s} to vertex {@code v}.
     *
     * @param v the destination vertex
     * @return {@code true} if there is a path from the source vertex
     * {@code s} to vertex {@code v}; {@code false} otherwise
     * @throws IllegalArgumentException unless {@code 0 <= v < V}
     */
    public boolean hasPathTo(int v) {
        validateVertex(v);
        return distTo[v] < Double.POSITIVE_INFINITY;
    }

    /**
     * Returns a shortest path from the source vertex {@code s} to vertex {@code v}.
     *
     * @return a shortest path from the source vertex {@code s} to vertex {@code v}
     * as an iterable of edges, and {@code null} if no such path
     * @throws IllegalArgumentException unless {@code 0 <= v < V}
     */
    public Iterable<Road> pathTo() {
        int v = roadTo.to();
        validateVertex(v);
        if (!hasPathTo(v)) return null;
        Stack<Road> path = new Stack<>();
        for (Road e = roadsTo[v]; e != null; e = roadsTo[e.from()]) {
            path.push(e);
        }
        return path;
    }


    // check optimality conditions:
    // (i) for all edges e:            distTo[e.to()] <= distTo[e.from()] + e.weight()
    // (ii) for all edge e on the SPT: distTo[e.to()] == distTo[e.from()] + e.weight()
    private boolean check(Graph G, int s) {

        // check that edge weights are non-negative
        for (Road r : G.edges()) {
            if (r.weight() < 0) {
                System.err.println("negative edge weight detected");
                return false;
            }
        }

        // check that distTo[v] and edgeTo[v] are consistent
        if (distTo[s] != 0.0 || roadsTo[s] != null) {
            System.err.println("distTo[s] and edgeTo[s] inconsistent");
            return false;
        }
        for (int v = 0; v < G.V(); v++) {
            if (v == s) continue;
            if (roadsTo[v] == null && distTo[v] != Double.POSITIVE_INFINITY) {
                System.err.println("distTo[] and edgeTo[] inconsistent");
                return false;
            }
        }

        // check that all edges e = v->w satisfy distTo[w] <= distTo[v] + e.weight()
        for (int v = 0; v < G.V(); v++) {
            for (Road r : G.adj(v)) {
                int w = r.to();
                if (distTo[v] + r.weight() < distTo[w]) {
                    System.err.println("edge " + r + " not relaxed");
                    return false;
                }
            }
        }

        // check that all edges e = v->w on SPT satisfy distTo[w] == distTo[v] + e.weight()
        for (int w = 0; w < G.V(); w++) {
            if (roadsTo[w] == null) continue;
            Road r = roadsTo[w];
            int v = r.from();
            if (w != r.to()) return false;
            if (distTo[v] + r.weight() != distTo[w]) {
                System.err.println("edge " + r + " on shortest path not tight");
                return false;
            }
        }
        return true;
    }

    // throw an IllegalArgumentException unless {@code 0 <= v < V}
    private void validateVertex(int v) {
        int V = distTo.length;
        if (v < 0 || v >= V)
            throw new IllegalArgumentException("vertex " + v + " is not between 0 and " + (V - 1));
    }

}

