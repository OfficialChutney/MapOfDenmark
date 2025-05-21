package com.mapofdenmark.Model.Graph;

import com.mapofdenmark.Model.ADT.Pair;
import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.Elements.Place;
import com.mapofdenmark.Model.Parsing.Restriction;
import com.mapofdenmark.Model.Parsing.Turn;
import com.mapofdenmark.Utility.DistanceUtil;
import com.mapofdenmark.Model.Elements.Address;
import com.mapofdenmark.Model.Graph.GraphADT.Graph;
import com.mapofdenmark.Model.Graph.GraphADT.IndexMinPQ;
import com.mapofdenmark.Model.Graph.GraphADT.Road;

import java.awt.geom.Point2D;
import java.util.*;
import java.util.List;

/**
 * Finds shortest routes on a road network using A* (and landmarks if available).
 * <p>
 * You can search from one address to another or precompute distances
 * from a landmark to speed up many queries.
 * </p>
 */
public class Pathfinder {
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
     * Set up A* search from a start to end address.
     * <p>
     * Checks that weights are valid, picks the nearest road segments,
     * then runs a bidirectional A* until the best meeting point is found.
     * </p>
     *
     * @param G                the road graph to search
     * @param addressFromTo    array with source and target Address
     * @param transportOption  whether to travel by car, bike, or foot
     * @param isDebugMode      if true, record all visited edges
     * @throws IllegalArgumentException if no path exists or weights are invalid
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

        System.out.println("Num of intersections: " + G.V());

        this.G = G;

        TRO = transportOption;

        visited = new boolean[G.V()];
        visitedBack = new boolean[G.V()];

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

        from = roadFrom.from();
        to = roadTo.to();

        if (!G.connectedNonPrivate(from, to, transportOption)) {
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

        // relax vertices in order of distance from from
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

        assert check(G, from);
    }

    /**
     * Prepare for landmark-based distance queries.
     * <p>
     * Initializes internal tables for later calls to startLandmarkPathing().
     * Doesn't run any search yet.
     * </p>
     *
     * @param G   the road graph
     * @param TRO travel mode for landmark routing
     */
    public Pathfinder(Graph G, TransportOption TRO) {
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

    /**
     * Compute and return distances from a landmark to all nodes.
     * <p>
     * Runs forward and reverse Dijkstra from the nearest road to the place,
     * then returns two arrays: [0] distances from landmark to node,
     * [1] distances from node back to landmark.
     * </p>
     *
     * @param place the landmark location
     * @return a 2×V array of floats: first row is to-nodes, second is from-nodes
     */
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

    /**
     * Estimates remaining cost using the “ALT” (A*, Landmarks, Triangle‑inequality) heuristic.
     * <p>
     * For each landmark Lᵢ, it takes max{ d(Lᵢ→t) − d(Lᵢ→v), d(v→Lᵢ) − d(t→Lᵢ) } and returns the maximum
     * of those and the straight‑line (Euclidean) estimate. This is admissible and consistent.
     * </p>
     *
     * @param t      target vertex index
     * @param v      current vertex index
     * @return ALT heuristic estimate h(v)
     * @see <a href="https://doi.org/10.1145/1066157.1066175">Goldberg & Werneck, SEA 2005</a>
     */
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

    /**
     * Computes the straight‑line (Euclidean or Haversine) estimate between two points.
     * <p>
     * If traveling by car, divides the great‑circle distance by maxSpeed to
     * convert kilometers into time units; otherwise returns raw distance.
     * </p>
     *
     * @param source geographic start point
     * @param target geographic end point
     * @return admissible A* heuristic
     * @see <a href="https://en.wikipedia.org/wiki/Haversine_formula">Haversine formula</a>
     */
    private double AStarheuristics(Point2D.Float source, Point2D.Float target) {
        double distance = DistanceUtil.distance(source.getY(), source.getX(), target.getY(), target.getX());
        if (TRO == TransportOption.CAR) {
            return distance / maxSpeed;
        } else {
            return distance;
        }
    }

    /**
     * Distance of best path from the start to vertex v.
     *
     * @param v destination vertex index
     * @return shortest-path cost, or Infinity if unreachable
     * @throws IllegalArgumentException unless 0 ≤ v < number of vertices
     */
    public double distTo(int v) {
        validateVertex(v);
        return distTo[v];
    }

    /**
     * Check if there is a forward path from the source to v.
     *
     * @param v target vertex index
     * @return true if reachable in forward search
     * @throws IllegalArgumentException unless 0 ≤ v < number of vertices
     */
    public boolean hasPathToForward(int v) {
        validateVertex(v);
        return distTo[v] < Double.POSITIVE_INFINITY || roadsTo[v] != null;
    }

    /**
     * Check if there is a backward path from the target back to u.
     *
     * @param u vertex index to check
     * @return true if reachable in reverse search
     * @throws IllegalArgumentException unless 0 ≤ u < number of vertices
     */
    public boolean hasPathToBackward(int u) {
        validateVertex(u);
        return distFrom[u] < Double.POSITIVE_INFINITY || roadsFrom[u] != null;
    }


    /**
     * Reconstruct the best path found by the bidirectional search.
     * <p>
     * Combines the forward and backward search trees at the meeting point
     * and returns the full route as a list of Road segments plus its bounding box.
     * </p>
     *
     * @return a Pair holding the path's Bound and the List of Road edges
     * @throws IllegalArgumentException if no path was found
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

    /**
     * Check if a road can be used under current mode and landmark flag.
     *
     * @param r          the road segment
     * @param isLandmark true if this is part of landmark precompute
     * @return false when road is private and not allowed, else matches mode
     */
    public boolean isLegalRoad(Road r, boolean isLandmark) {

        if (!isLandmark) {
            if (G.connectedPrivate(roadFrom.from(), roadTo.to(), TRO) && r.isPrivateRoad()) return false;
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

    /**
     * Return the list of edges visited during forward search (debug only).
     *
     * @return edges touched during forward expansion
     */
    public List<Road> getVisitedList() {
        System.out.println("Pathfinder visited: " + visitedQueue.size());
        return visitedQueue;
    }

    /**
     * Return the list of edges visited during backward search (debug only).
     *
     * @return edges touched during reverse expansion
     */
    public List<Road> getVisitedBackList() {
        System.out.println("Pathfinder visited Back: " + visitedBackQueue.size());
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

        long leavingWayID = isReverse ? prev.getID() : next.getID();

        List<Restriction> restrictions = G.getRestrictionMap().getOrDefault(viaNode, Collections.emptyList());

        for (Restriction res : restrictions) {
            if (res.getExcepted() != null && res.getExcepted().contains(TRO)) continue;

            if (res.getFrom() != arrivingWayID) continue;
            if (res.getTo() != leavingWayID) continue;

            return computeTurnCorrect(t, res);
        }

        return true;
    }

    /**
     * Check if a turn from one road to another is allowed by restrictions.
     *
     * @param t  turn
     * @param res true if checking reverse search
     * @return false when a restriction blocks this turn
     */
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

    /**
     * Computes the signed turn angle between two road segments.
     * <p>
     * Angle is measured at the shared endpoint B between segment A→B and B→C:
     * θ = atan2( (A→B)×(B→C), (A→B)·(B→C) ), then normalized to [0,360).
     * </p>
     *
     * @param prev the incoming segment
     * @param next the outgoing segment
     * @return turn angle in degrees, clockwise from “straight ahead”
     * @see <a href="https://en.wikipedia.org/wiki/Dot_product#Angle_between_two_vectors">Dot‑product angle</a>
     * @see <a href="https://en.wikipedia.org/wiki/Cross_product#2D_cross_product">2D cross‑product</a>
     */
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

