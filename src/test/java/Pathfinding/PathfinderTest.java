package Pathfinding;

import com.mapofdenmark.Controller.UIControllers.LoadingController;
import com.mapofdenmark.Model.Elements.*;
import com.mapofdenmark.Model.Graph.GraphADT.Graph;
import com.mapofdenmark.Model.Graph.GraphADT.Road;
import com.mapofdenmark.Model.Graph.GraphHandler;
import com.mapofdenmark.Model.Graph.Pathfinder;
import com.mapofdenmark.Model.Graph.TransportOption;
import com.mapofdenmark.Model.Parsing.ElementTypes;
import com.mapofdenmark.Model.Parsing.Restriction;
import com.mapofdenmark.Model.Parsing.RestrictionType;
import com.mapofdenmark.Model.Parsing.Turn;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class PathfinderTest {
    private Pathfinder pathfinder;
    private DummyGraph graph;

    static class StubRoad extends Road {
        private final long id;
        private final boolean privateRoad, bike, walk, car;

        StubRoad(float[] coords) {
            this(coords, 0L, false, true, true, true);
        }
        StubRoad(float[] coords, long id, boolean privateRoad, boolean car, boolean bike, boolean walk) {
            super(1L, coords);
            this.id = id;
            this.privateRoad = privateRoad;
            this.car = car;
            this.bike = bike;
            this.walk = walk;
        }
        @Override public int from() { return 0; }
        @Override public int to()   { return 1; }
        @Override public List<com.mapofdenmark.Model.Elements.Node> getNodes() { return List.of(); }
        @Override public float[] coords() { return coords; }
        @Override public long getID() { return id; }
        @Override public Bound getBound() { return new Bound(); }
        @Override public String getName() { return "stub"; }
        @Override public double weight() { return 1; }
        @Override public int getMaxSpeed() { return 1; }
        @Override public boolean isPrivateRoad() { return privateRoad; }
        @Override public boolean isBike() { return bike; }
        @Override public boolean isWalk() { return walk; }
        @Override public boolean isCar() { return car; }
    }

    // Dummy Graph stub
    static class DummyGraph extends Graph {
        @Override public boolean connectedPrivate(int v, int u, TransportOption option) { return true; }
        @Override public Map<Integer, List<Restriction>> getRestrictionMap() {
            return super.getRestrictionMap() == null ? Collections.emptyMap() : super.getRestrictionMap();
        }
    }

    @BeforeEach
    void setUp() {
        graph = new DummyGraph();
        pathfinder = new Pathfinder(graph, TransportOption.CAR);
    }

    @Test
    void testComputeAngleAndClassifyStraight() {
        float[] prev = {0,0, 1,0};
        float[] next = {1,0, 2,0};
        double ang = invokeComputeAngle(prev, next);
        assertEquals(0.0, ang, 1e-6);
        assertEquals(Turn.STRAIGHT, invokeClassifyTurn(ang));
    }

    @Test
    void testComputeAngleAndClassifyLeft() {
        float[] prev = {0,0, 1,0};
        float[] next = {1,0, 1,1};
        double ang = invokeComputeAngle(prev, next);
        assertTrue(ang >= 45 && ang <= 135);
        assertEquals(Turn.LEFT, invokeClassifyTurn(ang));
    }

    @Test
    void testComputeAngleAndClassifyRight() {
        float[] prev = {0,0, 1,0};
        float[] next = {1,0, 1,-1};
        double ang = invokeComputeAngle(prev, next);
        assertTrue(ang >= 225 && ang <= 315);
        assertEquals(Turn.RIGHT, invokeClassifyTurn(ang));
    }

    @Test
    void testComputeAngleAndClassifyUturn() {
        float[] prev = {0,0, 1,0};
        float[] next = {1,0, 0,0};
        double ang = invokeComputeAngle(prev, next);
        assertTrue(ang > 135 && ang < 225);
        assertEquals(Turn.UTURN, invokeClassifyTurn(ang));
    }

    @Test
    void testComputeTurnCorrectRestrictions() {
        Restriction res = new Restriction(1L, 2L, RestrictionType.NO_LEFT_TURN);
        graph.setRestrictionMap(Map.of(0, List.of(res)));
        boolean allowed = pathfinder.computeTurnCorrect(Turn.LEFT, res);
        assertFalse(allowed);
        Restriction res2 = new Restriction(1L, 2L, RestrictionType.ONLY_STRAIGHT_ON);
        boolean allowed2 = pathfinder.computeTurnCorrect(Turn.LEFT, res2);
        assertFalse(allowed2);
        boolean allowed3 = pathfinder.computeTurnCorrect(Turn.STRAIGHT, res2);
        assertTrue(allowed3);
    }

    @Test
    void testIsLegalRoad_NonLandmarkBranch() {
        Node nodeA = new Node(201L, 0f, 0f);
        Node nodeB = new Node(202L, 1f, 0f);
        Way wayAB = new com.mapofdenmark.Model.Elements.Way(301L);
        wayAB.addNodes(List.of(nodeA, nodeB));
        GraphHandler gh = new GraphHandler();
        gh.addToRoadMap(wayAB, 10, true, true, true, true, true, false);
        Graph graph = gh.constructGraph(List.of(wayAB), null);

        Address addrA = new Address(new Node(nodeA.x, nodeA.y));
        addrA.setStreet("streetone");
        Address addrB = new Address(new Node(nodeB.x, nodeB.y));
        addrB.setStreet("streetTwo");

        Pathfinder pf = new Pathfinder(graph, new Address[]{ addrA, addrB }, TransportOption.CAR, false);


        StubRoad privateRoad = new StubRoad(new float[]{0,0,1,0}, 999L, true, true, true, true);
        assertFalse(
                pf.isLegalRoad(privateRoad, false), "Private roads should be illegal in the non-landmark branch");

        StubRoad carOnly = new StubRoad(new float[]{0,0,1,0}, 998L, false, true, false, false);
        assertTrue(
                pf.isLegalRoad(carOnly, false), "Car-only roads should be legal in CAR mode");

        StubRoad bikeOnly = new StubRoad(new float[]{0,0,1,0}, 997L, false, false, true, false);
        assertFalse(
                pf.isLegalRoad(bikeOnly, false), "Bike-only roads must be illegal in CAR mode");

        pf = new Pathfinder(graph, new Address[]{ addrA, addrB }, TransportOption.BIKE, false);
        assertTrue(pf.isLegalRoad(bikeOnly, false), "Bike-only roads should be legal in BIKE mode");
        assertFalse(pf.isLegalRoad(carOnly, false), "Car-only roads must be illegal in BIKE mode");
    }


    private double invokeComputeAngle(float[] prevCoords, float[] nextCoords) {
        try {
            var m = Pathfinder.class.getDeclaredMethod("computeAngle", Road.class, Road.class);
            m.setAccessible(true);
            Road prev = new StubRoad(prevCoords);
            Road next = new StubRoad(nextCoords);
            return (double) m.invoke(pathfinder, prev, next);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private Turn invokeClassifyTurn(double angle) {
        try {
            var m = Pathfinder.class.getDeclaredMethod("classifyTurn", double.class);
            m.setAccessible(true);
            return (Turn) m.invoke(pathfinder, angle);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void testFindsShortestPathABC() {
        Node nodeA = new Node(101L, 0f, 0f);
        Node nodeB = new Node(102L, 1f, 0f);
        Node nodeC = new Node(103L, 2f, 0f);

        com.mapofdenmark.Model.Elements.Way wayAB = new com.mapofdenmark.Model.Elements.Way(201L);
        wayAB.addNodes(List.of(nodeA, nodeB));
        com.mapofdenmark.Model.Elements.Way wayBC = new com.mapofdenmark.Model.Elements.Way(202L);
        wayBC.addNodes(List.of(nodeB, nodeC));

        GraphHandler gh = new GraphHandler();
        gh.addToRoadMap(wayAB,  10, true,true, true, true, true,false);
        gh.addToRoadMap(wayBC,  10, true, true, true, true, true, false);


        Graph graph = gh.constructGraph(List.of(wayAB, wayBC), (LoadingController)null);

        Place placeA = new Place(nodeA, "A", ElementTypes.PLACE_CITY);
        Place placeC = new Place(nodeC, "C", ElementTypes.PLACE_CITY);
        Address addrA = new Address(new Node(nodeA.x,nodeA.y));
        Address addrC = new Address(new Node(nodeC.x, nodeC.y));

        Pathfinder pf = new Pathfinder(graph, new Address[]{ addrA, addrC }, TransportOption.CAR,false);

        var result = pf.pathTo();
        Bound bound = result.getLeft();
        java.util.List<Road> path = result.getRight();

        assertEquals(2, path.size(), "Should have exactly 2 edges in the A→C path");

        Road rAB = path.get(0);
        Road rBC = path.get(1);
        assertEquals(graph.adj(rAB.from()).iterator().next().from(), rAB.from());
        assertEquals(rAB.to(), nodeB.getID(), "First edge must land on B");
        assertEquals(rBC.from(), rAB.to(),"Second edge must start where first ended");
        assertEquals(rBC.to(), nodeC.getID(), "Then reach C");
    }
}
