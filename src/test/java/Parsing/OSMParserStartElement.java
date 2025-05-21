package Parsing;

import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.Elements.Node;
import com.mapofdenmark.Model.Elements.Way;
import com.mapofdenmark.Model.Elements.Relation;
import com.mapofdenmark.Model.Parsing.ContentWrapper;
import com.mapofdenmark.Model.Parsing.ElementTypes;
import com.mapofdenmark.Model.Parsing.NodeStorage;
import com.mapofdenmark.Model.Parsing.OSMParser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OSMParserStartElement {
    private OSMParser parser;
    private static final float LON_FACTOR = -0.56F;

    @BeforeEach
    void setUp() throws Exception {
        parser = new OSMParser(null, "testfile.osm", null) {
            @Override
            public void makeObjectFile(ContentWrapper cw) {
                // no-op
            }
        };
        parser.startDocument();
    }

    @Test
    void testStartElement_nd() throws Exception {
        // First, set initial map bounds so updateBound can adjust it
        AttributesImpl boundsAtts = new AttributesImpl();
        boundsAtts.addAttribute("", "", "minlon", "CDATA", "0.0");
        boundsAtts.addAttribute("", "", "minlat", "CDATA", "0.0");
        boundsAtts.addAttribute("", "", "maxlon", "CDATA", "10.0");
        boundsAtts.addAttribute("", "", "maxlat", "CDATA", "5.0");
        parser.startElement("", "", "bounds", boundsAtts);

        // Insert a node into storage
        Node original = new Node(500L, 1.0f, 2.0f);

        // access private nodeStorage and add node
        NodeStorage storage = (NodeStorage) getField("nodeStorage");
        storage.addNode(original);

        // Simulate <nd ref="500"/>
        AttributesImpl atts = new AttributesImpl();
        atts.addAttribute("", "", "ref", "CDATA", "500");

        parser.startElement("", "", "nd", atts);

        // Node counter incremented
        assertEquals(1, original.getLinkCounter());
        // Node added to currentNodes
        List<Node> current = (List<Node>) getField("currentNodes");
        assertTrue(current.contains(original));

        // Bound updated to include node coords
        Bound b = (Bound) getField("mapBound");
        assertNotNull(b);
        // original at (1,2) => x=1*lonFactor, y=-2 => lon/lat updates
        float expectedLon = LON_FACTOR;
        float expectedLat = -2.0f;

        assertTrue(b.getMinLon() <= expectedLon && b.getMaxLon() >= expectedLon, "Lon bound should include node.x");
        assertTrue(b.getMinLat() <= expectedLat && b.getMaxLat() >= expectedLat, "Lat bound should include node.y");
    }@Test
    void testStartElement_member_node() throws Exception {
        // setup storage and node
        Node original = new Node(600L, 3.0f, 4.0f);
        var storage = (com.mapofdenmark.Model.Parsing.NodeStorage) getField("nodeStorage");
        storage.addNode(original);

        // Simulate <member ref="600" type="node" role=""/>
        AttributesImpl atts = new AttributesImpl();
        atts.addAttribute("", "", "ref",  "CDATA", "600");
        atts.addAttribute("", "", "type", "CDATA", "node");
        atts.addAttribute("", "", "role", "CDATA", "inner");

        parser.startElement("", "", "member", atts);

        // currentNodes contains node
        List<Node> current = (List<Node>) getField("currentNodes");
        assertTrue(current.contains(original));
        // containsMoreThanRelation flag set
        assertTrue((Boolean)getField("containsMoreThanRelation"));
    }

    @Test
    void testStartElement_member_way() throws Exception {
        // setup a way in ways map
        Way way = new Way(700L);
        var ways = (HashMap<Long, Way>) getField("ways");
        ways.put(700L, way);
        // setup a relation context
        Relation rel = new Relation(10L);
        // inject into parser
        setField("currentRelation", rel);

        // Simulate <member ref="700" type="way" role="outer"/>
        AttributesImpl atts = new AttributesImpl();
        atts.addAttribute("", "", "ref",  "CDATA", "700");
        atts.addAttribute("", "", "type", "CDATA", "way");
        atts.addAttribute("", "", "role", "CDATA", "outer");

        parser.startElement("", "", "member", atts);

        // relation got the way in its outer list
        assertTrue(rel.getOuter().contains(way));
        assertTrue((Boolean)getField("containsMoreThanRelation"));
    }

    @Test
    void testStartElement_member_relation_missing() throws Exception {
        // no relations map entry for 800
        AttributesImpl atts = new AttributesImpl();
        atts.addAttribute("", "", "ref",  "CDATA", "800");
        atts.addAttribute("", "", "type", "CDATA", "relation");
        atts.addAttribute("", "", "role", "CDATA", "inner");

        parser.startElement("", "", "member", atts);
        // Since relations.get(800)==null, addRelation set false
        assertFalse((Boolean)getField("addRelation"));
    }

    @Test
    void testStartElement_tag_highway() throws Exception {
        // Simulate <tag k="highway" v="residential"/>
        AttributesImpl atts = new AttributesImpl();
        atts.addAttribute("", "", "k", "CDATA", "highway");
        atts.addAttribute("", "", "v", "CDATA", "residential");

        parser.startElement("", "", "tag", atts);
        // elementType and isHighway updated
        assertEquals(ElementTypes.HIGHWAY_RESIDENTIAL, getField("elementType"));

        assertTrue((Boolean)getField("isHighway"));
    }

    /** Helpers to reflectively get/set private fields on OSMParser */
    private Object getField(String name) throws Exception {
        Field f = OSMParser.class.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(parser);
    }

    private void setField(String name, Object value) throws Exception {
        Field f = OSMParser.class.getDeclaredField(name);
        f.setAccessible(true);
        f.set(parser, value);
    }
}