package com.mapofdenmark.Model.Graph;

import com.mapofdenmark.Model.ADT.Pair;
import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Utility.DistanceUtil;
import com.mapofdenmark.Model.Elements.Address;
import com.mapofdenmark.Model.Graph.GraphADT.Graph;
import com.mapofdenmark.Model.Graph.GraphADT.IndexMinPQ;
import com.mapofdenmark.Model.Graph.GraphADT.Road;
import com.mapofdenmark.Model.Elements.Way;

import java.awt.geom.Point2D;
import java.util.*;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Pathfinder {
    private double[] distTo, distFrom;          // distTo[v] = distance  of shortest s->v path
    private volatile Road[] roadsTo, roadsFrom;    // edgeTo[v] = last edge on shortest s->v path
    private volatile IndexMinPQ<Double> pq, qp;    // priority queue of vertices
    private Road roadFrom;
    private Road roadTo;
    private Point2D.Float target;
    private Point2D.Float source;
    private int maxSpeed;
    private volatile Map<Integer, Integer> visited, visitedBack;
    private volatile List<Road> visitedQueue, visitedBackQueue;
    private volatile int meetingPoint = -1;
    private ExecutorService executor;
    private Address from, to;
    private boolean isDebugMode;

    /**
     * Computes a shortest-paths tree from the source vertex {@code s} to every other
     * vertex in the edge-weighted digraph {@code G}.
     *
     * @param G           the edge-weighted digraph
     * @param addressFromTo the source vertex
     * @throws IllegalArgumentException if an edge weight is negative
     * @throws IllegalArgumentException unless {@code 0 <= s < V}
     */
    public Pathfinder(Graph G, Address[] addressFromTo, TransportOption transportOption, boolean isDebugMode) {
        maxSpeed = 0;
        for (Road r : G.edges()) {
            if (r.weight() < 0) {
                throw new IllegalArgumentException("edge " + r + " has negative weight");
            }
            maxSpeed = Math.max(maxSpeed, r.getMaxSpeed());
        }

        from = addressFromTo[0];
        to = addressFromTo[addressFromTo.length - 1];

        visited = new ConcurrentHashMap<>();
        visitedBack = new ConcurrentHashMap<>();

        this.isDebugMode = isDebugMode;

        if(isDebugMode) {
            visitedBackQueue = new LinkedList<>();
            visitedQueue = new LinkedList<>();
        } else {
            visitedBackQueue = null;
            visitedQueue = null;
        }


        System.out.println(addressFromTo[0]);
        System.out.println(addressFromTo[1]);

        roadFrom = G.getRoad(addressFromTo[0]);
        roadTo = G.getRoad(addressFromTo[1]);

        target = new Point2D.Float(roadTo.coords()[roadTo.coords().length - 2], roadTo.coords()[roadTo.coords().length - 1]);
        source = new Point2D.Float(roadFrom.coords()[0], roadFrom.coords()[1]);

        int s = roadFrom.from();

        distTo = new double[G.V()];
        distFrom = new double[G.V()];
        roadsTo = new Road[G.V()];
        roadsFrom = new Road[G.V()];

        validateVertex(s);

        for (int v = 0; v < G.V(); v++) {
            distTo[v] = Double.POSITIVE_INFINITY;
            distFrom[v] = Double.POSITIVE_INFINITY;
        }
        distFrom[roadTo.to()] = 0.0;
        distTo[s] = 0.0;

        long time1 = System.currentTimeMillis();

        // relax vertices in order of distance from s
        pq = new IndexMinPQ<>(G.V());
        qp = new IndexMinPQ<>(G.V());

        pq.insert(s, distTo[s] + heuristics(source, target,transportOption));
        qp.insert(roadTo.to(), heuristics(target, source, transportOption));

        executor = Executors.newFixedThreadPool(2);
        executor.submit(() -> performForwardSearch(G, transportOption, pq));
        executor.submit(() -> performReverseSearch(G, transportOption, qp));

        try {
            executor.shutdown();
            executor.awaitTermination(Long.MAX_VALUE, TimeUnit.NANOSECONDS);

        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        System.out.println("Pathfinder time: " + (System.currentTimeMillis() - time1) + " ms");

        assert check(G, s);
    }

    private void performForwardSearch(Graph G, TransportOption transportOption, IndexMinPQ<Double> pq) {
        while (!pq.isEmpty() && meetingPoint == -1) {
            int v = pq.delMin();
            if (visitedBack.containsKey(v)) {
                meetingPoint = v;
                visitedQueue.add(roadsTo[v]);
                break;
            }
            visited.put(v, 0);

            if(isDebugMode && roadsTo[v] != null) {
                visitedQueue.add(roadsTo[v]);
            }

            for (Road e : G.adj(v)) {
                relax(e, transportOption);
            }
        }
    }

    private void performReverseSearch(Graph G, TransportOption transportOption, IndexMinPQ<Double> qp) {
        while (!qp.isEmpty() && meetingPoint == -1) {
            int u = qp.delMin();
            if (visited.containsKey(u)) {
                meetingPoint = u;
                visitedBackQueue.add(roadsFrom[u]);
                break;
            }

            visitedBack.put(u, 0);

            if(isDebugMode && roadsFrom[u] != null) {
                visitedBackQueue.add(roadsFrom[u]);
            }

            for (Road r : G.adjBack(u)) {
                relaxBack(r, transportOption);
            }
        }
    }

    // relax edge e and update pq if changed
    private void relax(Road r, TransportOption transportOption) {
        int v = r.from(), w = r.to();
        double tentativeG;

        switch (transportOption) {
            case BIKE -> {
                if(r.isBike()) {
                    tentativeG = distTo[v] + r.getLength();
                } else {
                    tentativeG = Double.POSITIVE_INFINITY;
                }
            }
            case WALK -> {
                if(r.isWalk()) {
                    tentativeG = distTo[v] + r.getLength();
                } else {
                    tentativeG = Double.POSITIVE_INFINITY;
                }
            }
            default -> {
                if(r.isCar()) {
                    tentativeG = distTo[v] + r.weight();
                } else {
                    tentativeG = Double.POSITIVE_INFINITY;
                }
            }
        }

        if (tentativeG < distTo[w]) {
            distTo[w] = tentativeG;
            roadsTo[w] = r;

            float[] c = r.coords();
            Point2D.Float wCoord = new Point2D.Float(c[c.length - 2], c[c.length - 1]);
            double crowFlight = heuristics(wCoord, target, transportOption);

            double priority = distTo[w] + crowFlight;

            if (pq.contains(w)) {
                double oldF = pq.keyOf(w);
                if (priority < oldF) pq.decreaseKey(w, priority);
                // else: the PQ already has a better-or-equal entry for w, so do nothing
            } else {
                pq.insert(w, priority);
            }

        }
    }

    private void relaxBack(Road r, TransportOption transportOption) {
        int v = r.to(), w = r.from();
        double tentativeG;

        switch (transportOption) {
            case BIKE -> {
                if(r.isBike()) {
                    tentativeG = distFrom[v] + r.getLength();
                } else {
                    tentativeG = Double.POSITIVE_INFINITY;
                }
            }
            case WALK -> {
                if(r.isWalk()) {
                    tentativeG = distFrom[v] + r.getLength();
                } else {
                    tentativeG = Double.POSITIVE_INFINITY;
                }
            }
            default -> {
                if(r.isCar()) {
                    tentativeG = distFrom[v] + r.weight();
                } else {
                    tentativeG = Double.POSITIVE_INFINITY;
                }
            }
        }

        if (tentativeG < distFrom[w]) {
            distFrom[w] = tentativeG;
            roadsFrom[w] = r;

            float[] c = r.coords();
            Point2D.Float wCoord = new Point2D.Float(c[0], c[1]);
            double crowFlight = heuristics(wCoord, source, transportOption);

            double priority = distFrom[w] + crowFlight;

            if (qp.contains(w)) {
                double oldF = qp.keyOf(w);
                if (priority > oldF) qp.decreaseKey(w, priority);
            } else {
                qp.insert(w, priority);
            }
        }
    }

    private double heuristics(Point2D.Float source, Point2D.Float target, TransportOption transportOption){
        double distance = DistanceUtil.distance(source.getY(), source.getX() ,target.getY(), target.getX());
        if(!(transportOption == TransportOption.CAR)) {
            return distance;
        } else {
            return distance / maxSpeed;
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
    public Pair<Bound, List<Road>> pathTo() {
        if (meetingPoint == -1) return null;
        Bound pathBound = new Bound();
        List<Road> path = new LinkedList<>();
        Stack<Road> reversePath = new Stack<>();

        for (Road e = roadsTo[meetingPoint]; e != null; e = roadsTo[e.from()]) {
            pathBound.updateBound(e.getBound());
            path.add(e);
        }

        for (Road e = roadsFrom[meetingPoint]; e != null; e = roadsFrom[e.to()]) {
            pathBound.updateBound(e.getBound());
            reversePath.addFirst(e);
        }

        while (!reversePath.isEmpty()) path.addFirst(reversePath.pop());

        Road first = path.getFirst();
        Road last = path.getLast();
        path.removeFirst();
        path.removeLast();

        Point2D.Float bestFirstNode = null;
        double bestFirstDist = Double.POSITIVE_INFINITY;
        float x, y;
        for (int i = 0; i < first.coords().length / 2; i += 2) {
            x = first.coords()[i];
            y = first.coords()[i + 1];
            double dist = DistanceUtil.distance(x, y, from.getX(), from.getY());
            if (dist < bestFirstDist) {
                bestFirstNode = new Point2D.Float(x, y);
                bestFirstDist = dist;
            }
        }

        Point2D.Float bestLastNode = null;
        double bestLastDist = Double.POSITIVE_INFINITY;
        for (int i = 0; i < last.coords().length / 2; i += 2) {
            x = last.coords()[i];
            y = last.coords()[i + 1];
            double dist = DistanceUtil.distance(x, y, to.getX(), to.getY());
            if (dist < bestLastDist) {
                bestLastNode = new Point2D.Float(x, y);
                bestLastDist = dist;
            }
        }

        if (bestFirstNode == null || bestLastNode == null) throw new IllegalStateException();

        int firstIndex = 0;
        int lastIndex = last.coords().length / 2;

        for (int i = 0; i < first.coords().length / 2; i += 2) {
            if (Way.pointsEqual(bestFirstNode, new Point2D.Float(first.coords()[i], first.coords()[i + 1]))) {
                firstIndex = i / 2;
                break;
            }
        }

        for (int i = 0; i < last.coords().length / 2; i += 2) {
            if (Way.pointsEqual(bestLastNode, new Point2D.Float(last.coords()[i], last.coords()[i + 1]))) {
                lastIndex = i / 2;
                break;
            }
        }

        Road newFirst = new Road(
                first.getID(),
                Arrays.copyOfRange(first.coords(), firstIndex, first.coords().length)
        );

        Road newLast = new Road(
                last.getID(),
                Arrays.copyOfRange(last.coords(), 0, lastIndex + 2)
        );

        path.addFirst(newFirst);
        path.add(newLast);

        return new Pair<>(pathBound, path);
    }

    // check optimality conditions:
    // (i) for all edges e:            distTo[e.to()] <= distTo[e.from()] + e.weight()
    // (ii) for all edge e on the SPT: distTo[e.to()] == distTo[e.from()] + e.weight()
    private boolean check(Graph G, int s) {

        // check that edge weights are non-negative
        for (Road r : G.edges()) {
            if (r.weight() < 0) {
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

    public List<Road> getVisitedList() {
        System.out.println("Pathfinder visited: " + visited.size());
        return visitedQueue;
    }

    public List<Road> getVisitedBackList() {
        System.out.println("Pathfinder visited Back: " + visitedBack.size());
        return visitedBackQueue;
    }
}

