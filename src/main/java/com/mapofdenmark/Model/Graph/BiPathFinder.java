package com.mapofdenmark.Model.Graph;

import com.mapofdenmark.Model.DistanceUtil;
import com.mapofdenmark.Model.Elements.Address;
import com.mapofdenmark.Model.Graph.GraphADT.Graph;
import com.mapofdenmark.Model.Graph.GraphADT.IndexMinPQ;
import com.mapofdenmark.Model.Graph.GraphADT.Road;

import java.awt.geom.Point2D;
import java.util.*;

public class BiPathFinder extends Thread {
    private Graph G;
    private TransportOption transportOption;

    private double[] distToStart, distToEnd;
    private Road[] roadsToStart, roadsToEnd;
    private IndexMinPQ<Double> pqStart, pqEnd;
    private Set<Integer> visitedStart, visitedEnd;

    private Road roadFrom;
    private Road roadTo;
    private Point2D.Float target;
    private int maxSpeed;
    private Address[] addressFromTo;

    private int meetingPoint = -1;

    public BiPathFinder(Graph G, Address[] addressFromTo, TransportOption transportOption) {
        this.G = G;
        this.transportOption = transportOption;
        this.addressFromTo = addressFromTo;

        initialize();
        search();
    }

    private void initialize() {
        maxSpeed = 0;
        for (Road r : G.edges()) {
            maxSpeed = Math.max(maxSpeed, r.getMaxSpeed());
        }

        roadFrom = G.getRoad(addressFromTo[0]);
        roadTo = G.getRoad(addressFromTo[1]);

        distToStart = new double[G.V()];
        distToEnd = new double[G.V()];
        roadsToStart = new Road[G.V()];
        roadsToEnd = new Road[G.V()];

        Arrays.fill(distToStart, Double.POSITIVE_INFINITY);
        Arrays.fill(distToEnd, Double.POSITIVE_INFINITY);

        pqStart = new IndexMinPQ<>(G.V());
        pqEnd = new IndexMinPQ<>(G.V());
        visitedStart = new HashSet<>();
        visitedEnd = new HashSet<>();

        distToStart[roadFrom.from()] = 0.0;
        distToEnd[roadTo.to()] = 0.0;

        pqStart.insert(roadFrom.from(), heuristic(roadFrom.coords()[0], roadFrom.coords()[1]));
        pqEnd.insert(roadTo.to(), 0.0);

        target = new Point2D.Float(roadTo.coords()[roadTo.coords().length - 2], roadTo.coords()[roadTo.coords().length - 1]);
    }

    private void search() {
        while (!pqStart.isEmpty() && !pqEnd.isEmpty()) {
            if (!pqStart.isEmpty()) {
                int v = pqStart.delMin();
                visitedStart.add(v);
                if (visitedEnd.contains(v)) {
                    meetingPoint = v;
                    return;
                }
                for (Road r : G.adj(v)) {
                    relax(r, true);
                }
            }

            if (!pqEnd.isEmpty()) {
                int v = pqEnd.delMin();
                visitedEnd.add(v);
                if (visitedStart.contains(v)) {
                    meetingPoint = v;
                    return;
                }
                for (Road r : G.adj(v)) {
                    relax(r, false);
                }
            }
        }
    }

    private void relax(Road r, boolean forward) {
        int from = forward ? r.from() : r.to();
        int to = forward ? r.to() : r.from();

        double tentativeG;

        switch (transportOption) {
            case BIKE -> tentativeG = r.isBike() ? r.getLength() : Double.POSITIVE_INFINITY;
            case WALK -> tentativeG = r.isWalk() ? r.getLength() : Double.POSITIVE_INFINITY;
            default -> tentativeG = r.isCar() ? r.weight() : Double.POSITIVE_INFINITY;
        }

        if (forward) {
            if (distToStart[from] + tentativeG < distToStart[to]) {
                distToStart[to] = distToStart[from] + tentativeG;
                roadsToStart[to] = r;
                double priority = distToStart[to] + heuristic(r.coords()[r.coords().length - 2], r.coords()[r.coords().length - 1]);
                if (pqStart.contains(to)) pqStart.decreaseKey(to, priority);
                else pqStart.insert(to, priority);
            }
        } else {
            if (distToEnd[from] + tentativeG < distToEnd[to]) {
                distToEnd[to] = distToEnd[from] + tentativeG;
                roadsToEnd[to] = r;
                if (pqEnd.contains(to)) pqEnd.decreaseKey(to, distToEnd[to]);
                else pqEnd.insert(to, distToEnd[to]);
            }
        }
    }

    private double heuristic(float x, float y) {
        double distance = DistanceUtil.distance(y, x, target.y, target.x);
        return (transportOption == TransportOption.CAR) ? distance / maxSpeed : distance;
    }

    public Iterable<Road> pathTo() {
        if (meetingPoint == -1) return null;
        Stack<Road> path = new Stack<>();

        // Reconstruct forward path
        for (int v = meetingPoint; roadsToStart[v] != null; v = roadsToStart[v].from()) {
            path.push(roadsToStart[v]);
        }

        // Reconstruct backward path (in reverse)
        Stack<Road> backward = new Stack<>();
        for (int v = meetingPoint; roadsToEnd[v] != null; v = roadsToEnd[v].to()) {
            backward.push(roadsToEnd[v]);
        }

        while (!backward.isEmpty()) {
            path.push(backward.pop());
        }

        return path;
    }

    @Override
    public void run() {
        // Optional: if you want Pathfinder to run in a Thread
    }
}
