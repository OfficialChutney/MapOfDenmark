package com.mapofdenmark.View;

import com.mapofdenmark.Model.Parsing.ElementTypes;
import javafx.scene.paint.Color;

public class ElementTypeColorMap {
    static Color getColorForElementType(ElementTypes elementType) {
        return switch (elementType) {

            // Highways
            case HIGHWAY_MOTORWAY -> Color.DARKGRAY;
            case HIGHWAY_PRIMARY, HIGHWAY_SECONDARY, HIGHWAY_TERTIARY -> Color.ORANGE;
            case HIGHWAY_RESIDENTIAL, HIGHWAY_UNCLASSIFIED -> Color.LIGHTGRAY;
            case HIGHWAY_CYCLEWAY -> Color.MEDIUMSEAGREEN;
            case HIGHWAY_FOOTWAY, HIGHWAY_PEDESTRIAN, PEDESTRIAN_AREA -> Color.SANDYBROWN;
            case HIGHWAY_SERVICE -> Color.GRAY;

            // Landuse
            case LANDUSE_RESIDENTIAL -> Color.BEIGE;
            case LANDUSE_FOREST, NATURAL_WOOD -> Color.FORESTGREEN;
            case LANDUSE_MEADOW, LANDUSE_GRASS -> Color.LIGHTGREEN;
            case LANDUSE_INDUSTRIAL -> Color.DIMGRAY;
            case LANDUSE_RETAIL -> Color.LIGHTSALMON;
            case LANDUSE_CEMETERY -> Color.DARKOLIVEGREEN;
            case LANDUSE_FARMLAND -> Color.DARKGREEN;


            // Leisure
            case LEISURE_PARK -> Color.MEDIUMSEAGREEN;
            case LEISURE_PLAYGROUND -> Color.HOTPINK;
            case LEISURE_STADIUM -> Color.INDIANRED;

            // Building
            case BUILDING_BUILDING -> Color.DARKRED;
            case BUILDING_SCHOOL -> Color.ROYALBLUE;
            case BUILDING_TRAIN_STATION -> Color.SLATEGRAY;

            // Natural
            case NATURAL_WATER, WATERWAY_WATER_STREAM , WATERWAY_WATER_RIVER -> Color.DODGERBLUE;
            case NATURAL_COASTLINE -> Color.CADETBLUE;
            case NATURAL_SAND -> Color.KHAKI;
            case NATURAL_SCRUB -> Color.YELLOWGREEN;
            case NATURAL_WETLAND -> Color.TEAL;

            // Amenity
            case AMENITY_PARKING -> Color.LIGHTSTEELBLUE;

            // Man-made
            case MAN_MADE_PIER, MAN_MADE_EMBANKMENT -> Color.BURLYWOOD;

            // Railway
            case RAILWAY_RAIL, RAILWAY_LIGHT_RAIL -> Color.BLACK;
            case RAILWAY_PLATFORM -> Color.DARKSLATEGRAY;

            // Places
            case PLACE_CITY -> Color.MAROON;
            case PLACE_TOWN -> Color.DARKMAGENTA;
            case PLACE_SUBURB -> Color.PLUM;
            case PLACE_NEIGHBOURHOOD -> Color.LAVENDER;

            default -> Color.BLACK; // Fallback for undefined or unused types
        };
    }


}


