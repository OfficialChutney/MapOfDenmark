package KDTree;

import com.mapofdenmark.Model.KDTree.KDNode;
import com.mapofdenmark.Model.Parsing.ElementTypes;
import com.mapofdenmark.Model.Elements.Node;
import com.mapofdenmark.Model.Elements.Place;
import org.junit.jupiter.api.Test;
import java.awt.geom.Point2D;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class KDTreeTest {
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
}