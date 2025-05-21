package Parsing;

import com.mapofdenmark.Model.Elements.Node;
import com.mapofdenmark.Model.Elements.Way;
import com.mapofdenmark.Model.Parsing.ContentWrapper;
import com.mapofdenmark.Model.Parsing.NodeStorage;
import com.mapofdenmark.Model.Parsing.OSMParser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for OSMParser.endElement and its integration with startElement.
 */
class OSMParserEndElementTest {
    private OSMParser parser;
    private static final float LON_FACTOR = -0.56F;

    @BeforeEach
    void setUp() throws Exception {
        parser = new OSMParser(null, "test.osm", null) {
            @Override
            public void makeObjectFile(ContentWrapper cw) {
                //Override makeObjectFile so it doesnt start another thread when testing.
            }
        };
        parser.startDocument();
    }

    @Test
    void testEndElement_nodeAddsToStorage() throws Exception {
        // Simulate <node id="42" lon="5.0" lat="6.0"/>
        AttributesImpl atts = new AttributesImpl();
        atts.addAttribute("", "", "id",  "CDATA", "42");
        atts.addAttribute("", "", "lon", "CDATA", "5.0");
        atts.addAttribute("", "", "lat", "CDATA", "6.0");
        parser.startElement("", "", "node", atts);

        // Before endElement, nodeStorage should not have the node yet
        NodeStorage storage = (NodeStorage) getField("nodeStorage");
        assertNull(storage.get(42L), "Storage empty before endElement");

        parser.endElement("", "", "node");

        float delta = 1e-6F;
        // Now the node should be in storage
        Node stored = storage.get(42L);
        assertNotNull(stored, "Node should be added to nodeStorage after endElement");
        assertEquals(42L, stored.getID());
        // assert the coordinates are equal with delta
        assertEquals(5.0F * LON_FACTOR, stored.x, delta);
        assertEquals(-6.0F, stored.y, delta);
    }

    @Test
    void testEndElement_wayClearsState() throws Exception {
        // Simulate <way id="100"/>
        AttributesImpl atts = new AttributesImpl();
        atts.addAttribute("", "", "id", "CDATA", "100");
        parser.startElement("", "", "way", atts);

        // Need to insert node into storage
        Node n = new Node(200L, 1.0F, 2.0F);
        NodeStorage storage = (NodeStorage) getField("nodeStorage");
        storage.addNode(n);

        // Add one <nd> so currentWay has nodes

        AttributesImpl ndAtts = new AttributesImpl();
        ndAtts.addAttribute("", "", "ref", "CDATA", "200");
        parser.startElement("", "", "nd", ndAtts);
        parser.endElement("", "", "way");

        // After endElement, currentWay should be reset to null
        assertNull(getField("currentWay"), "currentWay should be cleared after endElement(way)");

        // currentNodes should be a fresh list
        List<?> currentNodes = (List<?>) getField("currentNodes");
        assertNotNull(currentNodes);
        assertTrue(currentNodes.isEmpty(), "currentNodes should be empty after endElement");
    }

    /** Reflection helper to access private fields. */
    private Object getField(String name) throws Exception {
        Field f = OSMParser.class.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(parser);
    }
}
