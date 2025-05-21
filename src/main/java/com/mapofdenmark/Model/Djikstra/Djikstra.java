package com.mapofdenmark.Model.Djikstra;

import com.mapofdenmark.Model.ADT.Pair;
import com.mapofdenmark.Model.Elements.*;
import com.mapofdenmark.Utility.DistanceUtil;
import com.mapofdenmark.Model.Djikstra.GraphADT.Graph;
import com.mapofdenmark.Model.Djikstra.GraphADT.IndexMinPQ;
import com.mapofdenmark.Model.Djikstra.GraphADT.Road;

import java.awt.geom.Point2D;
import java.util.*;
import java.util.List;

/**
 * This is our pathfinder class, which computes the shortest path from a source to a target address.
 * It builds on the Djikstra algorithm from Algortihms Fourth Edition by Robert Sedgewick and Kevin Wayne.
 * It is optimized using Bidirectional Search aswell as A*, Landmarks, Triangle inequality (known as ALT-search).
 * Source for Bidirectional Search and ALT search is from Mcgeoch, C. (2008). Experimental Algorithms, 7th International Workshop.
 * Aswell as from Delling, D., Sanders, P., Schultes, D., Wagner, D. (2009). Engineering Route Planning Algorithms
 */
public class Djikstra {
    private double[] distTo, distFrom;          // distTo[v] = distance  of shortest s->v path
    private volatile Road[] roadsTo, roadsFrom;    // edgeTo[v] = last edge on shortest s->v path
    private volatile IndexMinPQ<Double> pq, qp;    // priority queue of vertices
    private Road roadFrom;
    private Road roadTo;
    private Point2D.Float target;
    private Point2D.Float source;
    private int maxSpeed;
    private boolean[] visited, visitedBack;
    private List<Road> visitedQueue, visitedBackQueue;
    private int meetingPoint = -1;
    private int from, to;
    private boolean isDebugMode;
    private final TransportOption TRO;
    private final Graph G;
    private double bestMu = Double.POSITIVE_INFINITY;

    /**
     * Computes a shortest-paths tree from the source vertex {@code from} to a target vertex {@code to}.
     * vertex in the edge-weighted digraph {@code G}. This constructor ensures the use of ALT Search and Bidirectional Djikstra.
     * @param G             the edge-weighted digraph
     * @param addressFromTo the array of the target and source address.
     * @param isDebugMode if the pathfinder should record every edge it visits to visualize in a debug mode.
     * @throws IllegalArgumentException if an edge weight is negative
     * @throws IllegalArgumentException unless {@code 0 <= s < V}
     */
    public Djikstra(Graph G, Address[] addressFromTo, TransportOption transportOption, boolean isDebugMode) {
        TRO = transportOption;
        this.G = G;
        roadFrom = G.getRoad(addressFromTo[0], TRO);
        roadTo = G.getRoad(addressFromTo[1], TRO);
        from = roadFrom.from();
        to = roadTo.to();
        this.isDebugMode = isDebugMode;
        target = new Point2D.Float(roadTo.coords()[roadTo.coords().length - 2], roadTo.coords()[roadTo.coords().length - 1]);
        source = new Point2D.Float(roadFrom.coords()[0], roadFrom.coords()[1]);
        startPathing();
    }
    /**
     * Computes a shortest-paths tree from the source vertex {@code from} to a target vertex {@code to}.
     * vertex in the edge-weighted digraph {@code G}. This constructor ensures the use of ALT Search and Bidirectional Djikstra.
     * This constructor is only used for UnitTests.
     * @param G             the edge-weighted digraph
     * @param from the source vertex.
     * @param to the target vertex.
     * @throws IllegalArgumentException if an edge weight is negative
     * @throws IllegalArgumentException unless {@code 0 <= s < V}
     */
    public Djikstra(Graph G, int from, int to) {
        TRO = TransportOption.CAR;
        this.G = G;
        this.from = from;
        this.to = to;
        isDebugMode = false;
        source = G.adj(from).iterator().next().getFirstNode();
        target = G.adj(to).iterator().next().getLastNode();
        startPathing();

    }

    /**
     * Computes a shortest-paths tree from the source vertex {@code s} to every other
     * vertex in the edge-weighted digraph {@code G}. This constructor ensures only the normal Djikstra algorithm without any optimizations is used.
     * This is only used for computing the shortest paths tree for landmarks (used for ALT-search optimization).
     * @param G             the edge-weighted digraph
     * @throws IllegalArgumentException if an edge weight is negative
     * @throws IllegalArgumentException unless {@code 0 <= s < V}
     */
    public Djikstra(Graph G, TransportOption TRO) {
        this.TRO = TRO;
        this.G = G;
        maxSpeed = 0;
        for (Road r : G.edges()) {
            if (r.weight() < 0) {
                System.out.println("Negative weight");
                throw new IllegalArgumentException("edge " + r + " has negative weight");
            }
            maxSpeed = Math.max(maxSpeed, r.getMaxSpeed());
        }


        distTo = new double[G.V()];
        distFrom = new double[G.V()];
        roadsTo = new Road[G.V()];
        roadsFrom = new Road[G.V()];
        pq = new IndexMinPQ<>(G.V());
        qp = new IndexMinPQ<>(G.V());
        for (int v = 0; v < G.V(); v++) {
            distTo[v] = Double.POSITIVE_INFINITY;
            distFrom[v] = Double.POSITIVE_INFINITY;
        }
    }

    /** Starts the Djikstra Algorthm **/
    private void startPathing() {
        maxSpeed = 0;
        for (Road r : G.edges()) {
            if (r.weight() < 0) {
                System.out.println("Negative weight");
                throw new IllegalArgumentException("edge " + r + " has negative weight");
            }
            maxSpeed = Math.max(maxSpeed, r.getMaxSpeed());
        }

        visited = new boolean[G.V()];
        visitedBack = new boolean[G.V()];

        if (isDebugMode) {
            visitedBackQueue = new LinkedList<>();
            visitedQueue = new LinkedList<>();
            visitedBackQueue.add(roadTo);
            visitedQueue.add(roadFrom);
        } else {
            visitedBackQueue = null;
            visitedQueue = null;
        }




        if (!G.connected(from, to, TRO, true)) {
            System.out.println("Not connected in UF");
            throw new IllegalArgumentException("No path found");
        }

        distTo = new double[G.V()];
        distFrom = new double[G.V()];
        roadsTo = new Road[G.V()];
        roadsFrom = new Road[G.V()];

        validateVertex(from);
        validateVertex(to);

        for (int v = 0; v < G.V(); v++) {
            distTo[v] = Double.POSITIVE_INFINITY;
            distFrom[v] = Double.POSITIVE_INFINITY;
        }
        distFrom[to] = 0.0;
        distTo[from] = 0.0;

        long time1 = System.currentTimeMillis();

        pq = new IndexMinPQ<>(G.V());
        qp = new IndexMinPQ<>(G.V());

        pq.insert(from, distTo[from] + heuristics(to, from, source.x, source.y, target));
        qp.insert(to, heuristics(from, to, target.x, target.y, source));

        while (!pq.isEmpty() || !qp.isEmpty()) {
            double fF = pq.isEmpty() ? Double.POSITIVE_INFINITY : pq.minKey();
            double fB = qp.isEmpty() ? Double.POSITIVE_INFINITY : qp.minKey();


            if (fF + fB >= bestMu) {
                break;
            }


            if (fF < fB && !pq.isEmpty() || qp.isEmpty()) {
                performForwardSearch(G, pq, false);
            } else if (!qp.isEmpty()) {
                performReverseSearch(G, qp, false);
            }
        }

        System.out.println("Pathfinder time: " + (System.currentTimeMillis() - time1) + " ms");
    }

    public float[][] startLandmarkPathing(Place place) {

        long timeStart = System.currentTimeMillis();

        float[][] landmark = new float[2][G.V()];

        Road nearestRoad = G.getRoad(place, TRO);
        int s1 = nearestRoad.to();
        int s2 = nearestRoad.from();


        distTo[s1] = 0.0;
        distFrom[s1] = 0.0;
        pq.insert(s1, 0.0);
        qp.insert(s1, 0.0);
        distTo[s2] = 0.0;
        distFrom[s2] = 0.0;
        pq.insert(s2, 0.0);
        qp.insert(s2, 0.0);


        while (!pq.isEmpty()) performForwardSearch(G, pq, true);
        while (!qp.isEmpty()) performReverseSearch(G, qp, true);


        for (int i = 0; i < distTo.length; i++) {
            landmark[0][i] = (float) (distTo[i]);
        }

        for (int i = 0; i < distFrom.length; i++) {
            landmark[1][i] = (float) (distFrom[i]);
        }


        System.out.println("Time for pathing landmark: " + (System.currentTimeMillis() - timeStart));

        return landmark;

    }

    private void performForwardSearch(Graph G, IndexMinPQ<Double> pq, boolean pathLandmark) {

        int v = pq.delMin();


        if (pathLandmark || (visited != null && !visited[v])) {

            if (!pathLandmark) {

                visited[v] = true;

                if (visitedBack[v]) {
                    double candidate = distFrom[v] + distTo[v];
                    if (candidate < bestMu) {
                        bestMu = candidate;
                        meetingPoint = v;
                    }
                }

                if (isDebugMode && roadsTo[v] != null) {
                    visitedQueue.add(roadsTo[v]);
                }
            }

            for (Road e : G.adj(v)) {
                relax(e, pathLandmark);
            }
        }

    }


    private void performReverseSearch(Graph G, IndexMinPQ<Double> qp, boolean pathLandmark) {
        int u = qp.delMin();

        if (pathLandmark || (visitedBack != null && !visitedBack[u])) {

            if (!pathLandmark) {
                visitedBack[u] = true;

                if (visited[u]) {
                    double candidate = distFrom[u] + distTo[u];
                    if (candidate < bestMu) {
                        bestMu = candidate;
                        meetingPoint = u;
                    }
                }

                if (isDebugMode && roadsFrom[u] != null) {
                    visitedBackQueue.add(roadsFrom[u]);
                }
            }

            for (Road r : G.adjBack(u)) {
                relaxBack(r, pathLandmark);
            }

        }
    }

    // relax edge e and update pq if changed
    private void relax(Road r, boolean pathLandmark) {
        int v = r.from(), w = r.to();
        Road prev = roadsTo[v];

        if (!isLegalRoad(r, pathLandmark)) return;
        if (!turnAllowed(prev, r, false)) return;


        double tentativeG;
        if (TRO == TransportOption.CAR) {
            tentativeG = distTo[v] + r.weight();
        } else {
            tentativeG = distTo[v] + r.getLength();
        }


        if (tentativeG < distTo[w]) {
            distTo[w] = tentativeG;
            roadsTo[w] = r;

            double priority;

            if (pathLandmark) {
                priority = distTo[w];
            } else {
                float[] c = r.coords();
                double heuristics = heuristics(to, w, c[c.length - 2], c[c.length - 1], target);
                priority = distTo[w] + heuristics;
            }

            if (pq.contains(w)) {
                double oldKey = pq.keyOf(w);
                if (priority < oldKey) {
                    pq.decreaseKey(w, priority);
                }
            } else {
                pq.insert(w, priority);
            }

        }
    }

    private void relaxBack(Road r, boolean pathLandmark) {
        int v = r.to(), w = r.from();
        Road prev = roadsFrom[v];

        if (!isLegalRoad(r, pathLandmark)) return;
        if (!turnAllowed(prev, r, !pathLandmark)) return;


        double tentativeG;

        if (TRO == TransportOption.CAR) {
            tentativeG = distFrom[v] + r.weight();
        } else {
            tentativeG = distFrom[v] + r.getLength();
        }

        if (tentativeG < distFrom[w]) {
            distFrom[w] = tentativeG;
            roadsFrom[w] = r;

            double priority;

            if (pathLandmark) {
                priority = distFrom[w];
            } else {
                float[] c = r.coords();
                double heuristics = heuristics(from, w, c[0], c[1], source);
                priority = distFrom[w] + heuristics;
            }

            if (qp.contains(w)) {
                double oldKey = qp.keyOf(w);
                if (priority < oldKey) {
                    qp.decreaseKey(w, priority);
                }
            } else {
                qp.insert(w, priority);
            }
        }
    }

    private double heuristics(int t, int v, float x, float y, Point2D.Float target) {
        double euclid = AStarheuristics(new Point2D.Float(x,y), target);
        if (G.isAnyLandmarks()) {
            double alt = ALTheuristics(t,v);
            return Math.max(alt, euclid);
        }
        return euclid;
    }

    private double ALTheuristics(int t, int v) {
        float[][] lt = G.getLandmarkToNode(TRO);   // d(L_i → x)
        float[][] nl = G.getNodeToLandmark(TRO);   // d(x → L_i)
        double h = 0.0;
        int L = G.getNumOfLandmarks();

        for (int i = 0; i < L; i++) {
            float dLt = lt[i][t],  dLv = lt[i][v];
            if (!Float.isInfinite(dLt) && !Float.isInfinite(dLv)) {
                h = Math.max(h, dLt - dLv);
            }
            float dVli = nl[i][v], dTli = nl[i][t];
            if (!Float.isInfinite(dVli) && !Float.isInfinite(dTli)) {
                h = Math.max(h, dVli - dTli);
            }
        }
        return h;
    }


    private double AStarheuristics(Point2D.Float source, Point2D.Float target) {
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
        if (meetingPoint == -1) {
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

    public boolean isLegalRoad(Road r, boolean isLandmark) {

        if (!isLandmark) {
            if (G.connected(from, to, TRO, false) && r.isPrivateRoad()) return false;
        }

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



    // throw an IllegalArgumentException unless {@code 0 <= v < V}
    private void validateVertex(int v) {
        int V = distTo.length;
        if (v < 0 || v >= V) {
            System.out.println("vertex " + v + " is not between 0 and " + (V - 1));
            throw new IllegalArgumentException("vertex " + v + " is not between 0 and " + (V - 1));
        }
    }

    public List<Road> getVisitedList() {
        System.out.println("Pathfinder visited: " + visitedQueue.size());
        return visitedQueue;
    }

    public List<Road> getVisitedBackList() {
        System.out.println("Pathfinder visited Back: " + visitedBackQueue.size());
        return visitedBackQueue;
    }

    public boolean turnAllowed(Road prev, Road next, boolean isReverse) {

        if (prev == null || TRO == TransportOption.WALK || G.getRestrictionMap() == null) return true;

        int viaNode = isReverse ? prev.from() : prev.to();

        List<Restriction> restrictions = G.getRestrictionMap().getOrDefault(viaNode, Collections.emptyList());

        if(restrictions.isEmpty()) return true;


        double ang = isReverse
                ? computeAngle(next, prev)
                : computeAngle(prev, next);
        Turn t = classifyTurn(ang);


        long arrivingWayID = isReverse ? next.getID() : prev.getID();

        long leavingWayID = isReverse ? prev.getID() : next.getID();


        for (Restriction res : restrictions) {
            if (res.getExcepted() != null && res.getExcepted().contains(TRO)) continue;

            if (res.getFrom() != arrivingWayID) continue;
            if (res.getTo() != leavingWayID) continue;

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

    public double computeAngle(Road prev, Road next) {
        float[] p = prev.coords();

        double ax = p[p.length - 4], ay = p[p.length - 3];
        double bx = p[p.length - 2], by = p[p.length - 1];

        float[] n = next.coords();
        double cx, cy;
        if (n.length >= 4) {
            cx = n[2];
            cy = n[3];
        } else {
            cx = n[0];
            cy = n[1];
        }

        double vx1 = bx - ax, vy1 = by - ay;
        double vx2 = cx - bx, vy2 = cy - by;

        double angleRad = Math.atan2(vx1 * vy2 - vy1 * vx2, vx1 * vx2 + vy1 * vy2);
        double angleDeg = Math.toDegrees(angleRad);
        return (angleDeg + 360) % 360;
    }

    public Turn classifyTurn(double angDeg) {
        if (angDeg >= 45 && angDeg <= 135) return Turn.LEFT;
        else if (angDeg >= 225 && angDeg <= 315) return Turn.RIGHT;
        else if (angDeg > 135 && angDeg < 225) return Turn.UTURN;
        else return Turn.STRAIGHT;
    }

    public double getDistTo() {
        double distance = 0;
        if(distTo[meetingPoint] != Double.POSITIVE_INFINITY) {
            distance = distTo[meetingPoint];
        }

        if(distFrom[meetingPoint] != Double.POSITIVE_INFINITY) {
            distance += distFrom[meetingPoint];
        }

        return distance;
    }

}