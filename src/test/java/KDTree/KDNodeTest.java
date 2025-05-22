package KDTree;

import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.KDTree.KDItem;
import com.mapofdenmark.Model.KDTree.KDNode;
import com.mapofdenmark.Model.Elements.ElementTypes;
import com.mapofdenmark.Model.Elements.Node;
import com.mapofdenmark.Model.Elements.Place;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class KDNodeTest {
    private KDNode<Place> kdNode;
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
        List<Place> nodes = new ArrayList<>();
        Node node1 = new Node(1L, 10.0f, 20.0f);
        Node node2 = new Node(2L, 30.0f, 40.0f);
        place1 = new Place(node1, "CityA", ElementTypes.PLACE_CITY);
        place2 = new Place(node2, "TownB", ElementTypes.PLACE_TOWN);
        nodes.add(place1);
        nodes.add(place2);

        float lonMin = 30f;
        float latMin = 40f;
        long idMin = 2L;
        int N = 100;

        for (int i = 1; i < N; i++) {
            Node node = new Node(idMin+i, lonMin + (i*2), latMin + (i*2));
            nodes.add(new Place(node, "Not important", ElementTypes.PLACE_SUBURB));
        }

        kdNode = new KDNode<>(nodes, 1);
    }

    @Test
    void nearest_ReturnsClosestPlaceInTree() {
        Point2D.Float searchPoint = new Point2D.Float(5.0f, 15.0f);
        Place result = kdNode.nearest(searchPoint);
        assertEquals(place1, result);
    }

    @Test
    void rangeSearch_EvenDepth_IncludesLeftBranch() {
        Bound searchBound = new Bound(5.0f, 15.0f, 20.0f, 30.0f);
        List<Place> results = kdNode.rangeSearch(searchBound);
        assertTrue(results.contains(place1));
        assertFalse(results.contains(place2));
    }

    @Test
    void purge_ClearsChildReferences() {
        kdNode.purge();
        assertNull(kdNode.getLeftRef());
        assertNull(kdNode.getRightRef());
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

        float repLeft = kd.findRep(array, true);

        assertEquals(3f, repLeft, 1e-6f, "Representative left should be max x");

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

        float repLeft = kd.findRep(array, true);
        assertEquals(4f, repLeft, 1e-6f, "Representative left should be max y");

        float repRight = kd.findRep(array, false);
        assertEquals(-2f, repRight, 1e-6f, "Representative right should be min y");
    }

    @Test
    void testLeafCreationWhenSizeBelowLeafSize() {
        TestItem item = new TestItem(List.of(new Node(0, 0)), 1L);
        List<TestItem> list = List.of(item);
        KDNode<TestItem> kd = new KDNode<>(list, 2);
        assertNotNull(kd.getLeftRef(), "Left reference should not be null for leaf");
        assertNull(kd.getRightRef(), "Right reference should be null for leaf");
    }

    @Test
    void rangeSearch_EvenDepth_IncludesRightBranch() {
        Place left  = new Place(new Node(1L, 10f, 0f), "Left",  ElementTypes.PLACE_TOWN);
        Place right = new Place(new Node(2L, 30f, 0f), "Right", ElementTypes.PLACE_CITY);

        Place[] arr = new Place[]{ left, right };
        KDNode<Place> node = new KDNode<>(arr, 0, 1);

        Bound bound = new Bound(25f, Float.NEGATIVE_INFINITY, 35f, Float.POSITIVE_INFINITY);

        List<Place> results = node.rangeSearch(bound);
        assertTrue (results.contains(right), "Should find the RIGHT (x=30)");
        assertFalse(results.contains(left),  "Should NOT find the LEFT (x=10)");
    }


    @Test
    void rangeSearch_OddDepth_UsesLatitudeBranch() {
        Place low  = new Place(new Node(3L, 0f, 10f), "Low",  ElementTypes.PLACE_CITY);
        Place high = new Place(new Node(4L, 0f, 20f), "High", ElementTypes.PLACE_TOWN);

        Place[] arr = new Place[]{ low, high };
        KDNode<Place> node = new KDNode<>(arr,1,2);

        Bound bound = new Bound(0f, 15f, 5f, 25f);

        List<Place> results = node.rangeSearch(bound);
        assertTrue (results.contains(high), "Should find the HIGH (y=20)");
        assertFalse(results.contains(low),  "Should NOT find the LOW  (y=10)");
    }


}