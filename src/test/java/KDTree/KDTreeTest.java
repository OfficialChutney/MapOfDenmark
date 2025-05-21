package KDTree;

import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.Elements.Way;
import com.mapofdenmark.Model.KDTree.KDItem;
import com.mapofdenmark.Model.KDTree.KDNode;
import com.mapofdenmark.Model.KDTree.KDTree;
import com.mapofdenmark.Model.Parsing.ElementTypes;
import com.mapofdenmark.Model.Elements.Node;
import com.mapofdenmark.Model.Elements.Place;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import java.awt.geom.Point2D;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class KDTreeTest {
    static KDTree<TestItem> tree;
    static TestItem item00, item11, item22;
    static class TestItem implements KDItem {
        private final float x;
        private final float y;
        private final Bound bound;
        private String name;
        private final long id;

        TestItem(float x, float y) {
            this.x = x;
            this.y = y;
            this.id = System.identityHashCode(this);
            this.bound = new Bound();
            bound.setLon(x);
            bound.setLat(y);
            name = null;
        }

        @Override
        public Point2D.Float getFirstNode() {
            return new Point2D.Float(x, y);
        }

        @Override
        public List<Node> getNodes() {
            return List.of(new Node(1L, x, y));
        }

        @Override
        public float[] coords() {
            return new float[]{x, y};
        }

        @Override
        public Point2D.Float getLastNode() {
            return new Point2D.Float(x, y);
        }

        @Override
        public int numOfNodes() {
            return 1;
        }

        @Override
        public long getID() {
            return id;
        }

        @Override
        public String getType() {
            return "TestItem";
        }

        @Override
        public Bound getBound() {
            return bound;
        }

        @Override
        public void purgeToCoords(boolean purgeHighways) {

        }

        @Override
        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }

    @BeforeAll
    static void setup() {
        item00 = new TestItem(0f, 0f);
        item11 = new TestItem(1f, 1f);
        item22 = new TestItem(2f, 2f);
        List<TestItem> items = Arrays.asList(item00, item11, item22);
        // Use leafSize=1 to enforce tree splits
        tree = new KDNode<>(items, 1);
    }

    @Test
    void nearestNonDuplicate_ExcludesIgnoredPlaces() {
        Node node1 = new Node(1L, 10.0f, 20.0f);
        Node node2 = new Node(2L, 30.0f, 40.0f);
        Place place1 = new Place(node1, "CityA", ElementTypes.PLACE_CITY);
        Place place2 = new Place(node2, "CityB", ElementTypes.PLACE_CITY);
        KDNode<Place> node = new KDNode<>(List.of(place1, place2), 25);
        Set<Place> ignored = new HashSet<>();
        ignored.add(place1);
        Point2D.Float searchPoint = new Point2D.Float(15.0f, 25.0f);
        Place result = node.nearestNonDuplicate(searchPoint, ignored);
        assertEquals(place2, result);
    }

    @Test
    void nodesToCoordsTest() {
        List<Node> nodes = new ArrayList<>(List.of(new Node(1L, 2, 4),new Node(1L, 3, 6)));
        Way way = new Way(2l);
        way.addNodes(nodes);

        KDTree<Way> tree = new KDNode<>(List.of(way));
        tree.nodesToCoords();

        float[] expected = new float[]{2,4,3,6};

        assertArrayEquals(expected, way.coords(), "We expect that the reference object way at this time will have been purged from node object to float");
        assertNull(way.getNodeListExplicit());
    }



    @Test
    void testNearestNeighbor() {
        Point2D.Float query = new Point2D.Float(1.2f, 1.1f);
        TestItem nearest = tree.nearest(query);
        assertNotNull(nearest, "Nearest should not be null");
        assertEquals(item11, nearest, "Should find the item at (1,1)");
    }

    @Test
    void testNearestNeighborNameNotNull() {
        Point2D.Float query = new Point2D.Float(1.2f, 1.1f);
        item22.setName("I have name");

        TestItem nearest = tree.nearest(query, false);
        assertNotNull(nearest, "Nearest should not be null");
        assertEquals(item22, nearest, "Should find the item at (2,2). (1,1) is closer, but the name is null");
    }


}