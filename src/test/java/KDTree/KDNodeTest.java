package KDTree;

import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.KDTree.KDNode;
import com.mapofdenmark.Model.Parsing.ElementTypes;
import com.mapofdenmark.Model.Elements.Node;
import com.mapofdenmark.Model.Elements.Place;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.awt.geom.Point2D;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class KDNodeTest {
    private KDNode<Place> node;
    private Place place1;
    private Place place2;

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
}