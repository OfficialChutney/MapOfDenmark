package KDTree;

import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.KDTree.KDItem;
import com.mapofdenmark.Model.KDTree.KDNode;
import com.mapofdenmark.Model.Parsing.ElementTypes;
import com.mapofdenmark.Model.Elements.Node;
import com.mapofdenmark.Model.Elements.Place;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class KDNodeTest {
    private KDNode<Place> node;
    private Place place1;
    private Place place2;


    private static class TestItem implements KDItem {
        private final List<Node> nodes;
        private final long id;

        TestItem(List<Node> nodes, long id) {
            this.nodes = new ArrayList<>(nodes);
            this.id = id;
        }

        @Override
        public Point2D.Float getFirstNode() {
            Node n = nodes.get(0);
            return new Point2D.Float(n.x, n.y);
        }

        @Override
        public List<Node> getNodes() {
            return nodes;
        }

        @Override
        public float[] coords() {
            float[] arr = new float[nodes.size() * 2];
            for (int i = 0; i < nodes.size(); i++) {
                arr[i*2] = nodes.get(i).x;
                arr[i*2+1] = nodes.get(i).y;
            }
            return arr;
        }

        @Override
        public Point2D.Float getLastNode() {
            Node n = nodes.get(nodes.size() - 1);
            return new Point2D.Float(n.x, n.y);
        }

        @Override
        public int numOfNodes() {
            return nodes.size();
        }

        @Override
        public long getID() {
            return id;
        }

        @Override
        public Bound getBound() {
            // Not used in these tests
            return new Bound();
        }

        @Override
        public String getType() {
            return "TEST";
        }

        @Override
        public void purgeToCoords(boolean purgeHighways) {
            // no-op
        }

        @Override
        public String getName() {
            return "TestItem" + id;
        }
    }

    @BeforeEach
    void setUp() {
        Node node1 = new Node(1L, 10.0f, 20.0f);
        Node node2 = new Node(2L, 30.0f, 40.0f);
        place1 = new Place(node1, "CityA", ElementTypes.PLACE_CITY);
        place2 = new Place(node2, "TownB", ElementTypes.PLACE_TOWN);
        node = new KDNode<>(List.of(place1, place2), 25);
    }

    @Test
    void nearest_ReturnsClosestPlaceInTree() {
        Point2D.Float searchPoint = new Point2D.Float(15.0f, 25.0f);
        Place result = node.nearest(searchPoint);
        assertEquals(place1, result);
    }

    @Test
    void rangeSearch_ReturnsOverlappingPlaces() {
        // Use the Bound constructor: (minLon, minLat, maxLon, maxLat)
        Bound searchBound = new Bound(5.0f, 15.0f, 20.0f, 30.0f);
        List<Place> results = node.rangeSearch(searchBound);
        assertTrue(results.contains(place1));
        assertFalse(results.contains(place2));
    }

    @Test
    void purge_ClearsChildReferences() {
        node.purge();
        assertNull(node.getLeftRef());
        assertNull(node.getRightRef());
    }

    @Test
    void testConvertToArray() {
        TestItem item1 = new TestItem(List.of(new Node(1, 2)), 1L);
        TestItem item2 = new TestItem(List.of(new Node(3, 4)), 2L);
        List<TestItem> list = List.of(item1, item2);
        KDNode<TestItem> kd = new KDNode<>(list, 2);
        KDItem[] array = kd.convertToArray(list);
        assertEquals(2, array.length, "Array length should match list size");
        assertSame(item1, array[0], "First element should match list[0]");
        assertSame(item2, array[1], "Second element should match list[1]");
    }

    @Test
    void testFindRepEvenDepth() {
        Node n1 = new Node(1, 5);
        Node n2 = new Node(3, 2);
        TestItem left = new TestItem(List.of(n1, n2), 1L);
        TestItem right = new TestItem(List.of(new Node(-1, 0)), 2L);
        TestItem[] array = new TestItem[]{ left, right };
        KDNode<TestItem> kd = new KDNode<>(array, 0, 2);

        // Even depth, isLeft=true: max x among all nodes = max(1,3,-1) = 3
        float repLeft = kd.findRep(array, true);

        assertEquals(3f, repLeft, 1e-6f, "Representative left should be max x");

        // Even depth, isLeft=false: min x among all nodes = -1
        float repRight = kd.findRep(array, false);
        assertEquals(-1f, repRight, 1e-6f, "Representative right should be min x");
    }

    @Test
    void testFindRepOddDepth() {
        Node n1 = new Node(0, -2);
        Node n2 = new Node(5, 4);
        TestItem a = new TestItem(List.of(n1, n2), 1L);
        TestItem b = new TestItem(List.of(new Node(3, 1)), 2L);
        TestItem[] array = new TestItem[]{ a, b };
        KDNode<TestItem> kd = new KDNode<>(array, 1, 2);

        // Odd depth, isLeft=true: max y = max(-2,4,1) = 4
        float repLeft = kd.findRep(array, true);
        assertEquals(4f, repLeft, 1e-6f, "Representative left should be max y");

        // Odd depth, isLeft=false: min y = min(-2,4,1) = -2
        float repRight = kd.findRep(array, false);
        assertEquals(-2f, repRight, 1e-6f, "Representative right should be min y");
    }

    @Test
    void testLeafCreationWhenSizeBelowLeafSize() {
        TestItem item = new TestItem(List.of(new Node(0, 0)), 1L);
        List<TestItem> list = List.of(item);
        // leafSize=2, list size=1 => should create a leaf
        KDNode<TestItem> kd = new KDNode<>(list, 2);
        assertNotNull(kd.getLeftRef(), "Left reference should not be null for leaf");
        assertNull(kd.getRightRef(), "Right reference should be null for leaf");
    }


}