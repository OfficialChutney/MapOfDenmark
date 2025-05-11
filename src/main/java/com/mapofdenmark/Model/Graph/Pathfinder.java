package com.mapofdenmark.Model.Graph;

import com.mapofdenmark.Model.ADT.Pair;
import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.Parsing.Restriction;
import com.mapofdenmark.Model.Parsing.Turn;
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
    private final TransportOption TRO;
    private final Graph G;
    private volatile double bestMu = Double.POSITIVE_INFINITY;
    private volatile int bestMeetingNode = -1;
    private final Object muLock = new Object();

    /**
     * Computes a shortest-paths tree from the source vertex {@code s} to every other
     * vertex in the edge-weighted digraph {@code G}.
     *
     * @param G             the edge-weighted digraph
     * @param addressFromTo the source vertex
     * @throws IllegalArgumentException if an edge weight is negative
     * @throws IllegalArgumentException unless {@code 0 <= s < V}
     */
    public Pathfinder(Graph G, Address[] addressFromTo, TransportOption transportOption, boolean isDebugMode) {
        maxSpeed = 0;
        for (Road r : G.edges()) {
            if (r.weight() < 0) {
                System.out.println("Negative weight");
                throw new IllegalArgumentException("edge " + r + " has negative weight");
            }
            maxSpeed = Math.max(maxSpeed, r.getMaxSpeed());
        }

        this.G = G;

        from = addressFromTo[0];
        to = addressFromTo[addressFromTo.length - 1];

        TRO = transportOption;

        visited = new ConcurrentHashMap<>();
        visitedBack = new ConcurrentHashMap<>();

        this.isDebugMode = isDebugMode;

        roadFrom = G.getRoad(addressFromTo[0], TRO);
        roadTo = G.getRoad(addressFromTo[1], TRO);

        if (isDebugMode) {
            visitedBackQueue = new LinkedList<>();
            visitedQueue = new LinkedList<>();

            visitedBackQueue.add(roadTo);
            visitedQueue.add(roadFrom);
        } else {
            visitedBackQueue = null;
            visitedQueue = null;
        }

        target = new Point2D.Float(roadTo.coords()[roadTo.coords().length - 2], roadTo.coords()[roadTo.coords().length - 1]);
        source = new Point2D.Float(roadFrom.coords()[0], roadFrom.coords()[1]);

        int s = roadFrom.from();
        int u = roadTo.to();

        if (!G.connectedNonPrivate(s, u, transportOption)) {
            System.out.println("Not connected in UF");
            throw new IllegalArgumentException("No path found");
        }

        distTo = new double[G.V()];
        distFrom = new double[G.V()];
        roadsTo = new Road[G.V()];
        roadsFrom = new Road[G.V()];

        validateVertex(s);
        validateVertex(u);

        for (int v = 0; v < G.V(); v++) {
            distTo[v] = Double.POSITIVE_INFINITY;
            distFrom[v] = Double.POSITIVE_INFINITY;
        }
        distFrom[u] = 0.0;
        distTo[s] = 0.0;

        long time1 = System.currentTimeMillis();

        // relax vertices in order of distance from s
        pq = new IndexMinPQ<>(G.V());
        qp = new IndexMinPQ<>(G.V());

        pq.insert(s, distTo[s] + heuristics(source, target));
        qp.insert(roadTo.to(), heuristics(target, source));

        executor = Executors.newFixedThreadPool(2);
        executor.submit(() -> performForwardSearch(G, pq));
        executor.submit(() -> performReverseSearch(G, qp));

        try {
            executor.shutdown();
            executor.awaitTermination(Long.MAX_VALUE, TimeUnit.NANOSECONDS);

        } catch (InterruptedException e) {
            System.out.println("InterrupetException");
            e.printStackTrace();
        }

        if (bestMeetingNode < 0) {
            throw new IllegalArgumentException("No path found");
        }
        this.meetingPoint = bestMeetingNode;

        System.out.println("Pathfinder time: " + (System.currentTimeMillis() - time1) + " ms");

        assert check(G, s);
    }

    public Pathfinder(TransportOption TRO) {
        this.TRO = TRO;
        G = null;
    }

    private void performForwardSearch(Graph G, IndexMinPQ<Double> pq) {
        while (!pq.isEmpty() && pq.minKey() < bestMu) {
            int v = pq.delMin();
            if (visitedBack.containsKey(v)) {
                double candidate = distTo[v] + distFrom[v];
                synchronized (muLock) {
                    if (candidate < bestMu) {
                        bestMu = candidate;
                        bestMeetingNode = v;
                    }
                }
            }



            visited.put(v, 0);

            if (isDebugMode && roadsTo[v] != null) {
                visitedQueue.add(roadsTo[v]);
            }

            for (Road e : G.adj(v)) {
                relax(e);
            }
        }
    }

    private void performReverseSearch(Graph G, IndexMinPQ<Double> qp) {
        while (!qp.isEmpty() && qp.minKey() < bestMu) {
            int u = qp.delMin();
            if (visited.containsKey(u)) {
                double candidate = distTo[u] + distFrom[u];
                synchronized (muLock) {
                    if (candidate < bestMu) {
                        bestMu = candidate;
                        bestMeetingNode = u;
                    }
                }
            }

            visitedBack.put(u, 0);

            if (isDebugMode && roadsFrom[u] != null) {
                visitedBackQueue.add(roadsFrom[u]);
            }

            for (Road r : G.adjBack(u)) {
                relaxBack(r);
            }
        }

        System.out.println("Back PQ empty");
    }

    // relax edge e and update pq if changed
    private void relax(Road r) {
        int v = r.from(), w = r.to();
        Road prev = roadsTo[v];


        if (!isLegalRoad(r)) return;
        if (!turnAllowed(prev, r, false)) return;

        double tentativeG;
        if(TRO == TransportOption.CAR) {
            tentativeG = distTo[v] + r.weight();
        } else {
            tentativeG = distTo[v] + r.getLength();
        }


        if (tentativeG < distTo[w]) {
            distTo[w] = tentativeG;
            roadsTo[w] = r;

            float[] c = r.coords();
            Point2D.Float wCoord = new Point2D.Float(c[c.length - 2], c[c.length - 1]);
            double crowFlight = heuristics(wCoord, target);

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

    private void relaxBack(Road r) {
        int v = r.to(), w = r.from();
        Road prev = roadsFrom[v];

        if (!isLegalRoad(r)) return;
        if (!turnAllowed(prev, r, true)) return;


        double tentativeG;

        if(TRO == TransportOption.CAR) {
            tentativeG = distFrom[v] + r.weight();
        } else {
            tentativeG = distFrom[v] + r.getLength();
        }

        if (tentativeG < distFrom[w]) {
            distFrom[w] = tentativeG;
            roadsFrom[w] = r;

            float[] c = r.coords();
            Point2D.Float wCoord = new Point2D.Float(c[0], c[1]);
            double crowFlight = heuristics(wCoord, source);

            double priority = distFrom[w] + crowFlight;

            if (qp.contains(w)) {
                double oldF = qp.keyOf(w);
                if (priority < oldF) qp.decreaseKey(w, priority);
            } else {
                qp.insert(w, priority);
            }
        }
    }

    private double heuristics(Point2D.Float source, Point2D.Float target) {
        double distance = DistanceUtil.distance(source.getY(), source.getX(), target.getY(), target.getX());
        if (TRO == TransportOption.CAR) {
            return distance / maxSpeed;
        } else {
            return distance;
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
    public boolean hasPathToForward(int v) {
        validateVertex(v);
        return distTo[v] < Double.POSITIVE_INFINITY || roadsTo[v] != null;
    }

    /**
     * Returns true if there is a path from the target vertex {@code s} to vertex {@code v}.
     *
     * @param u the destination vertex
     * @return {@code true} if there is a path from the source vertex
     * {@code s} to vertex {@code v}; {@code false} otherwise
     * @throws IllegalArgumentException unless {@code 0 <= v < V}
     */
    public boolean hasPathToBackward(int u) {
        validateVertex(u);
        return distFrom[u] < Double.POSITIVE_INFINITY || roadsFrom[u] != null;
    }

    /**
     * Returns a shortest path from the source vertex {@code s} to vertex {@code v}.
     *
     * @return a shortest path from the source vertex {@code s} to vertex {@code v}
     * as an iterable of edges, and {@code null} if no such path
     * @throws IllegalArgumentException unless {@code 0 <= v < V}
     */
    public Pair<Bound, List<Road>> pathTo() {
        if (meetingPoint == -1 || !hasPathToBackward(meetingPoint) || !hasPathToForward(meetingPoint)) {
            System.out.println("No path in pathTo");
            throw new IllegalArgumentException("No path found");
        }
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

        path.addFirst(roadTo);
        path.add(roadFrom);

//        Point2D.Float bestFirstNode = null;
//        double bestFirstDist = Double.POSITIVE_INFINITY;
//        float x, y;
//        for (int i = 0; i < first.coords().length / 2; i += 2) {
//            x = first.coords()[i];
//            y = first.coords()[i + 1];
//            double dist = DistanceUtil.distance(y, x, to.y, to.x);
//            if (dist < bestFirstDist) {
//                bestFirstNode = new Point2D.Float(x, y);
//                bestFirstDist = dist;
//            }
//        }
//
//        Point2D.Float bestLastNode = null;
//        double bestLastDist = Double.POSITIVE_INFINITY;
//        for (int i = 0; i < last.coords().length / 2; i += 2) {
//            x = last.coords()[i];
//            y = last.coords()[i + 1];
//            double dist = DistanceUtil.distance(y, x, from.y, from.y);
//            if (dist < bestLastDist) {
//                bestLastNode = new Point2D.Float(x, y);
//                bestLastDist = dist;
//            }
//        }
//
//        if (bestFirstNode == null || bestLastNode == null) {
//            System.out.println("BestFirst != bestLast");
//            throw new IllegalStateException();
//        }
//
//        int firstIndex = 0;
//        int lastIndex = last.coords().length / 2;
//
//        for (int i = 0; i < first.coords().length / 2; i += 2) {
//            if (Way.pointsEqual(bestFirstNode, new Point2D.Float(first.coords()[i], first.coords()[i + 1]))) {
//                firstIndex = i / 2;
//                break;
//            }
//        }
//
//        for (int i = 0; i < last.coords().length / 2; i += 2) {
//            if (Way.pointsEqual(bestLastNode, new Point2D.Float(last.coords()[i], last.coords()[i + 1]))) {
//                lastIndex = i / 2;
//                break;
//            }
//        }
//
//        Road newFirst = new Road(
//                first.getID(),
//                Arrays.copyOfRange(first.coords(), firstIndex, first.coords().length)
//        );
//
//        Road newLast = new Road(
//                last.getID(),
//                Arrays.copyOfRange(last.coords(), 0, lastIndex + 2)
//        );
//
//        path.addFirst(newFirst);
//        path.add(newLast);

        return new Pair<>(pathBound, path);
    }


    public boolean isLegalRoad(Road r) {

        if (G.connectedPrivate(roadFrom.from(), roadTo.to(), TRO) && r.isPrivateRoad()) return false;


        switch (TRO) {
            case BIKE -> {
                return r.isBike();
            }
            case WALK -> {
                return r.isWalk();
            }
            default -> {
                return r.isCar();
            }
        }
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
        if (v < 0 || v >= V) {
            System.out.println("vertex " + v + " is not between 0 and " + (V - 1));
            throw new IllegalArgumentException("vertex " + v + " is not between 0 and " + (V - 1));
        }
    }

    public List<Road> getVisitedList() {
        System.out.println("Pathfinder visited: " + visited.size());
        return visitedQueue;
    }

    public List<Road> getVisitedBackList() {
        System.out.println("Pathfinder visited Back: " + visitedBack.size());
        return visitedBackQueue;
    }

    private boolean turnAllowed(Road prev, Road next, boolean isReverse) {

        if (prev == null || TRO == TransportOption.WALK) return true;

        double ang = isReverse
                ? computeAngle(next, prev)
                : computeAngle(prev, next);
        Turn t = classifyTurn(ang);

        int viaNode = isReverse ? prev.from() : prev.to();

        long arrivingWayID = isReverse ? next.getID() : prev.getID();

        long leavingWayID  = isReverse ? prev.getID() : next.getID();

        List<Restriction> restrictions = G.getRestrictionMap().getOrDefault(viaNode, Collections.emptyList());

        for (Restriction res : restrictions) {
            if (res.getExcepted() != null && res.getExcepted().contains(TRO)) continue;

            if (res.getFrom() != arrivingWayID) continue;
            if (res.getTo() != leavingWayID)  continue;

            return computeTurnCorrect(t, res);
        }

        return true;
    }


    public boolean computeTurnCorrect(Turn t, Restriction res) {
        switch (res.getType()) {
            case NO_LEFT_TURN -> {
                if (t == Turn.LEFT) return false;
            }
            case NO_RIGHT_TURN -> {
                if (t == Turn.RIGHT) return false;
            }
            case NO_STRAIGHT_ON -> {
                if (t == Turn.STRAIGHT) return false;
            }
            case NO_U_TURN -> {
                if (t == Turn.UTURN) return false;
            }
            case ONLY_LEFT_TURN -> {
                if (t != Turn.LEFT) return false;
            }
            case ONLY_RIGHT_TURN -> {
                if (t != Turn.RIGHT) return false;
            }
            case ONLY_STRAIGHT_ON -> {
                if (t != Turn.STRAIGHT) return false;
            }
            case ONLY_U_TURN -> {
                if (t != Turn.UTURN) return false;
            }
            case NO_ENTRY -> {
                return false;
            }
        }

        return true;
    }

    private double computeAngle(Road prev, Road next) {
        float[] p = prev.coords();
        // A = second‐to‐last point of prev
        double ax = p[p.length - 4], ay = p[p.length - 3];
        // B = last point of prev
        double bx = p[p.length - 2], by = p[p.length - 1];

        float[] n = next.coords();
        // C = second point of next (first node *after* B)
        double cx, cy;
        if (n.length >= 4) {
            cx = n[2];
            cy = n[3];
        } else {
            // fallback to the only point we have
            cx = n[0];
            cy = n[1];
        }

        double vx1 = bx - ax, vy1 = by - ay;
        double vx2 = cx - bx, vy2 = cy - by;

        double angleRad = Math.atan2(vx1 * vy2 - vy1 * vx2, vx1 * vx2 + vy1 * vy2);
        double angleDeg = Math.toDegrees(angleRad);
        return (angleDeg + 360) % 360;
    }

    private Turn classifyTurn(double angDeg) {
        if (angDeg >= 45 && angDeg <= 135) return Turn.LEFT;
        else if (angDeg >= 225 && angDeg <= 315) return Turn.RIGHT;
        else if (angDeg > 135 && angDeg < 225) return Turn.UTURN;
        else return Turn.STRAIGHT;
    }

}

