package KDTree;

import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.Elements.Way;
import com.mapofdenmark.Model.KDTree.KDLeaf;
import com.mapofdenmark.Model.Parsing.ElementTypes;
import com.mapofdenmark.Model.Elements.Node;
import com.mapofdenmark.Model.Elements.Place;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class KDLeafTest {
    private KDLeaf<Place> leaf;
    private Place place1;
    private Place place2;

    @BeforeEach
    void setUp() {
        Node node1 = new Node(1L, 10.0f, 20.0f);
        Node node2 = new Node(2L, 30.0f, 40.0f);
        place1 = new Place(node1, "CityA", ElementTypes.PLACE_CITY);
        place2 = new Place(node2, "TownB", ElementTypes.PLACE_TOWN);
        Place[] places = {place1, place2};
        leaf = new KDLeaf<>(places, 0);
    }

    @Test
    void getItems_ReturnsAllPlaces() {
        List<Place> items = leaf.getItems();
        assertEquals(2, items.size());
        assertTrue(items.contains(place1) && items.contains(place2));
    }

    @Test
    void nearest_ReturnsClosestPlace() {
        Point2D.Float searchPoint = new Point2D.Float(15.0f, 25.0f);
        Place result = leaf.nearest(searchPoint, Float.POSITIVE_INFINITY, null, null, true, null);
        assertEquals(place1, result);
    }

    @Test
    void rangeSearch_ReturnsPlacesWithinBounds() {
        // Use the Bound constructor: (minLon, minLat, maxLon, maxLat)
        Bound searchBound = new Bound(5.0f, 15.0f, 25.0f, 30.0f);
        List<Place> results = leaf.rangeSearch(searchBound);
        assertTrue(results.contains(place1));
        assertFalse(results.contains(place2));
    }

    @Test
    void purge_NullifiesInternalData() {
        leaf.purge();
        assertThrows(NullPointerException.class, () -> leaf.purge());
        assertNull(leaf.getBound());
    }

    @Test
    void constructor_InitializesBoundCorrectly() {
        Bound leafBound = leaf.getBound();
        assertEquals(10.0f, leafBound.getMinLon(), 0.001f);
        assertEquals(30.0f, leafBound.getMaxLon(), 0.001f);
        assertEquals(20.0f, leafBound.getMinLat(), 0.001f);
        assertEquals(40.0f, leafBound.getMaxLat(), 0.001f);
    }


}