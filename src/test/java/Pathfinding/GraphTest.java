package Pathfinding;

import com.mapofdenmark.Model.Dijkstra.GraphADT.Graph;
import com.mapofdenmark.Model.Dijkstra.TransportOption;
import com.mapofdenmark.Model.Dijkstra.GraphADT.Road;
import com.mapofdenmark.Model.Elements.Node;
import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.Elements.Restriction;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.geom.Point2D;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class GraphTest {
    private Graph graph;

    static class TestRoad extends Road {
        private final int from;
        private final int to;
        private final float lon;
        private final float lat;

        TestRoad(int from, int to, float lon, float lat) {
            super(new float[0]);
            this.from = from;
            this.to = to;
            this.lon = lon;
            this.lat = lat;
        }

        @Override
        public int from() { return from; }

        @Override
        public int to() { return to; }

        @Override
        public List<Node> getNodes() {
            return Collections.singletonList(new Node(0, lon, lat));
        }

        @Override
        public float[] coords() {
            return new float[]{lon, lat};
        }

        @Override
        public long getID() { return 0; }

        @Override
        public Bound getBound() { return new Bound(lon, lat, lon, lat); }

        @Override
        public String getName() { return "TestRoad"; }
    }

    @BeforeEach
    void setUp() {
        graph = new Graph();
    }

    @Test
    void testInitialVerticesAndEdges() {
        assertEquals(0, graph.V());
        assertEquals(0, graph.E());
        assertFalse(graph.isAnyLandmarks());
        assertNull(graph.getRestrictionMap());
    }

    @Test
    void testAddEdgeAndAdjacency() {
        TestRoad r1 = new TestRoad(0, 1, 10f, 20f);
        graph.addEdge(r1);
        assertEquals(2, graph.V(), "Graph should have vertices 0 and 1");
        assertEquals(1, graph.E());
        Iterable<Road> out = graph.adj(0);
        assertTrue(out.iterator().hasNext());
        assertSame(r1, out.iterator().next());

        Iterable<Road> incoming = graph.adjBack(1);
        assertTrue(incoming.iterator().hasNext());
        assertSame(r1, incoming.iterator().next());
    }

    @Test
    void testEdgesIterable() {
        TestRoad r1 = new TestRoad(0, 1, 0f, 0f);
        TestRoad r2 = new TestRoad(1, 2, 1f, 1f);
        graph.addEdge(r1);
        graph.addEdge(r2);
        List<Road> list = new ArrayList<>();
        for (Road r : graph.edges()) {
            list.add(r);
        }
        assertEquals(2, list.size());
        assertTrue(list.contains(r1) && list.contains(r2));
    }

    @Test
    void testAdjThrowsOnInvalidVertex() {
        assertThrows(IllegalArgumentException.class, () -> graph.adj(-1));
        assertThrows(IllegalArgumentException.class, () -> graph.adj(5));
        assertThrows(IllegalArgumentException.class, () -> graph.adjBack(-1));
        assertThrows(IllegalArgumentException.class, () -> graph.adjBack(5));
    }

    @Test
    void testLandmarkGettersAndIsAnyLandmarks() {
        float[][] l2nCar = {{0f,1f}};
        float[][] n2lCar = {{1f,0f}};
        float[][] l2nBike = {{2f,3f}};
        float[][] n2lBike = {{3f,2f}};
        graph.setLandMarks(l2nCar, n2lCar, l2nBike, n2lBike, 4);
        assertTrue(graph.isAnyLandmarks());
        assertSame(l2nCar, graph.getLandmarkToNode(TransportOption.CAR));
        assertSame(n2lCar, graph.getNodeToLandmark(TransportOption.CAR));
        assertSame(l2nBike, graph.getLandmarkToNode(TransportOption.BIKE));
        assertSame(n2lBike, graph.getNodeToLandmark(TransportOption.BIKE));
        assertEquals(4, graph.getNumOfLandmarks());
        assertSame(l2nCar, graph.getLandmarkToNode(null));
    }

    @Test
    void testRestrictionMapSetterGetter() {
        Map<Integer, List<Restriction>> map = new HashMap<>();
        graph.setRestrictionMap(map);
        assertSame(map, graph.getRestrictionMap());
    }


    @Test
    void testNearestRoadWithoutTree() {
        Point2D.Float p = new Point2D.Float(0f,0f);
        assertThrows(NullPointerException.class, () -> graph.getNearestRoad(p));
    }
}
