//package Pathfinding;
//
//import com.mapofdenmark.Model.Dijkstra.Dijkstra;
//import com.mapofdenmark.Model.Dijkstra.GraphADT.Graph;
//import com.mapofdenmark.Model.Dijkstra.GraphADT.Road;
//import com.mapofdenmark.Model.Dijkstra.GraphADT.RoadTagInfo;
//import com.mapofdenmark.Model.Dijkstra.TransportOption;
//import com.mapofdenmark.Model.Elements.Bound;
//import com.mapofdenmark.Model.Elements.Node;
//import com.mapofdenmark.Model.Elements.Place;
//import com.mapofdenmark.Model.Elements.ElementTypes;
//import com.mapofdenmark.Model.Elements.Restriction;
//import com.mapofdenmark.Model.Elements.RestrictionType;
//import com.mapofdenmark.Model.Elements.Turn;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//
//import java.awt.geom.Point2D;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//import java.util.*;
//
//public class DijkstraTest {
//
//    int numOfVertices;
//    Graph graph;
//    Dijkstra pfSimple;
//    Dijkstra pfWalk;
//
//    @BeforeEach
//    public void setup() {
//        numOfVertices = 20;
//        graph = new Graph();
//        List<Road> roads = new ArrayList<>();
//        RoadTagInfo rtg = new RoadTagInfo(true, true, true, true, true, 1, false);
//
//        int[][] edges = {
//                {0, 2, 5},   {0, 4, 2},   {0, 7, 7},   {0, 8, 2},   {0, 11, 4},  {0, 19, 7},
//                {1, 2, 6},   {1, 3, 7},   {1, 4, 6},   {1, 17, 4},
//                {2, 6, 6},   {2, 12, 4},  {2, 13, 7},
//                {3, 0, 1},   {3, 4, 10},
//                {4, 1, 1},   {4, 3, 3},   {4, 7, 7},   {4, 14, 9},  {4, 19, 1},
//                {5, 4, 2},   {5, 10, 3},  {5, 14, 6},  {5, 16, 6},
//                {6, 0, 10},  {6, 2, 8},   {6, 7, 8},   {6, 9, 9},
//                {7, 1, 4},   {7, 2, 1},   {7, 6, 1},   {7, 11, 4},
//                {8, 1, 7},   {8, 5, 2},   {8, 6, 6},   {8, 9, 4},   {8, 10, 8},  {8, 11, 3},  {8, 18, 9},
//                {9, 3, 8},   {9, 7, 1},   {9, 18, 5},
//                {10, 0, 9},  {10, 1, 6},  {10, 2, 10}, {10, 6, 9},  {10, 7, 3},  {10, 8, 2},  {10, 12, 10},
//                {11, 8, 8},  {11, 12, 9}, {11, 19, 9},
//                {12, 4, 9},  {12, 8, 2},  {12, 11, 5},
//                {13, 1, 7},  {13, 3, 6},  {13, 10, 2}, {13, 14, 1}, {13, 17, 3}, {13, 18, 6},
//                {14, 5, 9},  {14, 9, 4},  {14, 15, 6},
//                {15, 1, 2},  {15, 3, 8},  {15, 10, 4}, {15, 13, 5},
//                {16, 0, 5},  {16, 1, 5},  {16, 2, 10}, {16, 12, 9}, {16, 17, 7}, {16, 18, 6},
//                {17, 1, 5},  {17, 7, 7},  {17, 13, 5},
//                {18, 9, 4},  {18, 12, 1}, {18, 13, 8},
//                {19, 3, 1},  {19, 14, 3}
//        };
//        for (int i = 0; i < edges.length; i++) {
//            Road road = new Road(edges[i][0], edges[i][1], edges[i][2], rtg, "street", new Bound(i, i, i, i), new Node(i, i));
//            roads.add(road);
//            graph.addEdge(road);
//        }
//        graph.setTree(roads);
//
//        pfSimple = new Dijkstra(graph, TransportOption.CAR);
//        pfWalk   = new Dijkstra(graph, TransportOption.WALK);
//    }
//
//    @Test
//    public void AStarDjikstraTest() {
//        int target = 15;
//        int source = 0;
//
//        int[] expectedRoadTo = new int[]{target,14,5,8,source};
//        double expectedDistTo = 16.0;
//
//        Dijkstra pathfinder = new Dijkstra(graph, source, target);
//        List<Road> pathTo = pathfinder.pathTo().getRight();
//
//        int lastVertex = expectedRoadTo[expectedRoadTo.length-1];
//        for (int i = pathTo.size() - 2; i > 0 ; i--) {
//            Road r = pathTo.get(i);
//            assertEquals(lastVertex, r.from());
//            assertEquals(expectedRoadTo[i - 1], r.to());
//            lastVertex = expectedRoadTo[i - 1];
//        }
//        assertEquals(expectedDistTo, pathfinder.getDistTo());
//    }
//
//    @Test
//    public void ALTStarDjikstraTest() {
//        List<float[]> landMarkToNode = new LinkedList<>();
//        List<float[]> nodeToLandark = new LinkedList<>();
//        for (int i = 0; i < 10; i++) {
//            Dijkstra dj = new Dijkstra(graph, TransportOption.CAR);
//            int v = (int) (Math.random() * (graph.V() - 1));
//            Point2D.Float pointFloat = graph.adj(v).iterator().next().getFirstNode();
//            Node node = new Node (pointFloat.x, pointFloat.y);
//            float[][] landmarkPathing = dj.startLandmarkPathing(new Place(node, "street", ElementTypes.PLACE_SUBURB));
//            landMarkToNode.add(landmarkPathing[0]);
//            nodeToLandark.add(landmarkPathing[1]);
//        }
//
//
//
//        graph.setLandMarks(landMarkToNode.toArray(new float[0][]), nodeToLandark.toArray(new float[0][]), landMarkToNode.toArray(new float[0][]), nodeToLandark.toArray(new float[0][]), landMarkToNode.size());
//
//        int target = 15;
//        int source = 0;
//
//        int[] expectedRoadTo = new int[]{target,14,5,8,source};
//        double expectedDistTo = 16.0;
//
//        Dijkstra pathfinder = new Dijkstra(graph, source, target);
//        List<Road> pathTo = pathfinder.pathTo().getRight();
//
//        int lastVertex = expectedRoadTo[expectedRoadTo.length-1];
//        for (int i = pathTo.size() - 2; i > 0 ; i--) {
//            Road r = pathTo.get(i);
//            assertEquals(lastVertex, r.from());
//            assertEquals(expectedRoadTo[i - 1], r.to());
//            lastVertex = expectedRoadTo[i - 1];
//        }
//        assertEquals(expectedDistTo, pathfinder.getDistTo());
//    }
//
//    @Test
//    public void testComputeTurnCorrect() {
//        Restriction noLeft = new Restriction(1, 2, RestrictionType.NO_LEFT_TURN);
//        assertFalse(pfSimple.computeTurnCorrect(Turn.LEFT, noLeft));
//        assertTrue(pfSimple.computeTurnCorrect(Turn.RIGHT, noLeft));
//
//        Restriction onlyStraight = new Restriction(2, 3, RestrictionType.ONLY_STRAIGHT_ON);
//        assertTrue(pfSimple.computeTurnCorrect(Turn.STRAIGHT, onlyStraight));
//        assertFalse(pfSimple.computeTurnCorrect(Turn.LEFT, onlyStraight));
//
//        Restriction noEntry = new Restriction(3, 4, RestrictionType.NO_ENTRY);
//        assertFalse(pfSimple.computeTurnCorrect(Turn.RIGHT, noEntry));
//        assertFalse(pfSimple.computeTurnCorrect(Turn.STRAIGHT, noEntry));
//
//        Restriction noUturn = new Restriction(4, 5, RestrictionType.NO_U_TURN);
//        assertFalse(pfSimple.computeTurnCorrect(Turn.UTURN, noUturn));
//        assertTrue(pfSimple.computeTurnCorrect(Turn.RIGHT, noUturn));
//
//    }
//
//    @Test
//    public void testClassifyTurn() throws Exception {
//        assertEquals(Turn.LEFT, pfSimple.classifyTurn(90.0));
//        assertEquals(Turn.RIGHT, pfSimple.classifyTurn(270.0));
//        assertEquals(Turn.UTURN, pfSimple.classifyTurn(180.0));
//        assertEquals(Turn.STRAIGHT, pfSimple.classifyTurn(0.0));
//    }
//
//    @Test
//    public void testComputeAngle() {
//        Road road1 = new Road(new float[]{0, 1, 2, 4});
//        Road road2 = new Road(new float[]{4, 3, 6, 9});
//        int expectedDegree = 355;
//        int degree = (int) pfSimple.computeAngle(road1, road2);
//        assertEquals(expectedDegree, degree);
//    }
//
//    @Test
//    public void testLandmarkPathing() {
//        Place place = new Place(new Node(0, 0), "city", ElementTypes.PLACE_CITY);
//        Dijkstra dijkstra = new Dijkstra(graph, TransportOption.CAR);
//        float[][] dist = dijkstra.startLandmarkPathing(place);
//
//        for (float[] array : dist) {
//            for (float value : array) {
//                assertNotEquals(Float.POSITIVE_INFINITY,value);
//            }
//        }
//    }
//
//    @Test
//    public void turnAllowedTest() {
//
//        Road roadFrom = new Road(new float[]{0,0, 2, 5});
//        roadFrom.setFrom(0);
//        roadFrom.setTo(1);
//        roadFrom.setId(1L);
//        Road roadTo = new Road(new float[]{4,6, 5, 7});
//        roadTo.setId(2L);
//        roadTo.setFrom(0);
//        roadTo.setTo(4);
//
//        Turn t = pfSimple.classifyTurn(pfSimple.computeAngle(roadFrom, roadTo));
//        RestrictionType restrictionType = null;
//        switch (t) {
//            case LEFT -> restrictionType = RestrictionType.NO_LEFT_TURN;
//            case RIGHT -> restrictionType = RestrictionType.NO_RIGHT_TURN;
//            case STRAIGHT -> restrictionType = RestrictionType.NO_STRAIGHT_ON;
//            case UTURN -> restrictionType = RestrictionType.NO_U_TURN;
//            default -> fail("No correct turn computed");
//        }
//
//        Map<Integer, List<Restriction>> restrictionMap = new HashMap<>();
//
//        restrictionMap.put(roadFrom.to(), List.of(new Restriction(roadFrom.getID(), roadTo.getID(), restrictionType)));
//
//        graph.setRestrictionMap(restrictionMap);
//
//        boolean turnAllowed = pfSimple.turnAllowed(roadFrom, roadTo, false);
//
//        assertFalse(turnAllowed);
//
//    }
//}
