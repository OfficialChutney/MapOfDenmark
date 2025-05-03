package Parsing;

import com.mapofdenmark.Model.Parsing.ContentWrapper;
import com.mapofdenmark.Model.Parsing.ElementTypes;
import com.mapofdenmark.Model.Parsing.OSMParser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

class OSMParserNonParsingMethodsTest {

    private OSMParser parser;

    @BeforeEach
    void setUp() {
        // We don't need a real LoadingController or OSMReader for these tests
        parser = new OSMParser(/* reader */ null, "dummy.osm", /* lc */ null) {
            @Override
            public void makeObjectFile(ContentWrapper contentWrapper) {
                // no‐op to avoid disk I/O
            }
        };
        parser.clearValues();
    }

    @Test
    void testGetMaxSpeed_defaults() {
        // motorway → 130
        assertEquals(130, parser.getMaxSpeed(ElementTypes.HIGHWAY_MOTORWAY));
        // residential/service → 50
        assertEquals(50,  parser.getMaxSpeed(ElementTypes.HIGHWAY_RESIDENTIAL));
        assertEquals(50,  parser.getMaxSpeed(ElementTypes.HIGHWAY_SERVICE));
        // pedestrian/cycleway/path → 20
        assertEquals(20,  parser.getMaxSpeed(ElementTypes.HIGHWAY_PEDESTRIAN));
        assertEquals(20,  parser.getMaxSpeed(ElementTypes.HIGHWAY_CYCLEWAY));
        assertEquals(20,  parser.getMaxSpeed(ElementTypes.HIGHWAY_PATH));
        // everything else → 80
        assertEquals(80,  parser.getMaxSpeed(ElementTypes.HIGHWAY_SECONDARY));
    }

    @Test
    void testSetTagInfo_highwayFlagsAndType() throws Exception {
        // before calling, elementType should be null, isHighway false
        assertNull(getField("elementType"));
        assertFalse((Boolean)getField("isHighway"));

        // invoke with a highway tag
        parser.setTagInfo("highway", "motorway");

        // isHighway should now be true
        assertTrue((Boolean)getField("isHighway"));
        // elementType → HIGHWAY_MOTORWAY
        assertEquals(ElementTypes.HIGHWAY_MOTORWAY, getField("elementType"));
    }

    @Test
    void testSetTagInfo_buildingType() throws Exception {
        // building=school → BUILDING_SCHOOL
        parser.setTagInfo("building", "school");
        assertEquals(ElementTypes.BUILDING_SCHOOL, getField("elementType"));

        // building=train_station → BUILDING_TRAIN_STATION
        parser.clearValues();
        parser.setTagInfo("building", "train_station");
        assertEquals(ElementTypes.BUILDING_TRAIN_STATION, getField("elementType"));

        // any other → BUILDING_BUILDING
        parser.clearValues();
        parser.setTagInfo("building", "church");
        assertEquals(ElementTypes.BUILDING_BUILDING, getField("elementType"));
    }

    @Test
    void testClearValues_resetsState() throws Exception {
        // set some internal fields first
        parser.setTagInfo("highway", "motorway");
        assertNotNull(getField("elementType"));
        assertTrue((Boolean)getField("isHighway"));

        // clear them
        parser.clearValues();

        // elementType back to null
        assertNull(getField("elementType"));
        // highway flag reset to false
        assertFalse((Boolean)getField("isHighway"));
        // bikeable, driveable, walkable reset to true
        assertTrue((Boolean)getField("isBikeable"));
        assertTrue((Boolean)getField("isDriveable"));
        assertTrue((Boolean)getField("isWalkable"));
        // name back to null
        assertNull(getField("name"));
    }



    /**
     * Reflectively reads a private field from OSMParser.
     */
    private Object getField(String fieldName) throws Exception {
        Field f = OSMParser.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(parser);
    }
}
