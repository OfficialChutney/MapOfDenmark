package Parsing;

import com.mapofdenmark.Model.Parsing.ContentWrapper;
import com.mapofdenmark.Model.Elements.ElementTypes;
import com.mapofdenmark.Model.Parsing.OSMParser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

class OSMParserNonParsingMethodsTest {

    private OSMParser parser;

    @BeforeEach
    void setUp() {
        parser = new OSMParser(null, "dummy.osm", null) {
            @Override
            public void makeObjectFile(ContentWrapper contentWrapper) {
            }
        };
        parser.clearValues();
    }

    @Test
    void testGetMaxSpeed_defaults() {
        // 130 km/h max speed
        assertEquals(130, parser.getMaxSpeed(ElementTypes.HIGHWAY_MOTORWAY));
        // 50 km/h max speed
        assertEquals(50,  parser.getMaxSpeed(ElementTypes.HIGHWAY_RESIDENTIAL));
        assertEquals(50,  parser.getMaxSpeed(ElementTypes.HIGHWAY_SERVICE));
        // 20 km/h max speed
        assertEquals(20,  parser.getMaxSpeed(ElementTypes.HIGHWAY_PEDESTRIAN));
        assertEquals(20,  parser.getMaxSpeed(ElementTypes.HIGHWAY_CYCLEWAY));
        assertEquals(20,  parser.getMaxSpeed(ElementTypes.HIGHWAY_PATH));
        // 80 km/h max speed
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
        // elementType should be HIGHWAY_MOTORWAY
        assertEquals(ElementTypes.HIGHWAY_MOTORWAY, getField("elementType"));
    }

    @Test
    void testSetTagInfo_buildingType() throws Exception {
        // building school should be BUILDING_SCHOOL
        parser.setTagInfo("building", "school");
        assertEquals(ElementTypes.BUILDING_SCHOOL, getField("elementType"));

        // building train station should be BUILDING_TRAIN_STATION
        parser.clearValues();
        parser.setTagInfo("building", "train_station");
        assertEquals(ElementTypes.BUILDING_TRAIN_STATION, getField("elementType"));

        // any other building should be BUILDING_BUILDING
        parser.clearValues();
        parser.setTagInfo("building", "church");
        assertEquals(ElementTypes.BUILDING_BUILDING, getField("elementType"));
    }

    @Test
    void testClearValues_resetsState() throws Exception {
        // set some fields for clear value test
        parser.setTagInfo("highway", "motorway");
        assertNotNull(getField("elementType"));
        assertTrue((Boolean)getField("isHighway"));

        // we clear them
        parser.clearValues();

        // elementType should be null
        assertNull(getField("elementType"));
        // highway flag should be false
        assertFalse((Boolean)getField("isHighway"));
        // bikeable, driveable, walkable should be true
        assertTrue((Boolean)getField("isBikeable"));
        assertTrue((Boolean)getField("isDriveable"));
        assertTrue((Boolean)getField("isWalkable"));
        // name should be null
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
