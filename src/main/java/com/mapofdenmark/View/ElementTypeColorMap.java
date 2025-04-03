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
            case RESIDENTIAL -> Color.BEIGE;
            case FOREST, WOOD -> Color.FORESTGREEN;
            case MEADOW, GRASS -> Color.LIGHTGREEN;
            case INDUSTRIAL -> Color.DIMGRAY;
            case RETAIL -> Color.LIGHTSALMON;
            case CEMETERY -> Color.DARKOLIVEGREEN;
            case FARMLAND -> Color.DARKGREEN;


            // Leisure
            case PARK -> Color.MEDIUMSEAGREEN;
            case PLAYGROUND -> Color.HOTPINK;
            case STADIUM -> Color.INDIANRED;

            // Building
            case BUILDING -> Color.DARKRED;
            case BUILDING_SCHOOL -> Color.ROYALBLUE;
            case TRAIN_STATION -> Color.SLATEGRAY;

            // Natural
            case WATER, WATER_STREAM, WATER_RIVER -> Color.DODGERBLUE;
            case COASTLINE -> Color.CADETBLUE;
            case SAND -> Color.KHAKI;
            case SCRUB -> Color.YELLOWGREEN;
            case WETLAND -> Color.TEAL;

            // Amenity
            case PARKING -> Color.LIGHTSTEELBLUE;

            // Man-made
            case PIER, EMBANKMENT -> Color.BURLYWOOD;

            // Railway
            case RAIL, LIGHT_RAIL -> Color.BLACK;
            case PLATFORM -> Color.DARKSLATEGRAY;

            // Places
            case PLACE_CITY -> Color.MAROON;
            case PLACE_TOWN -> Color.DARKMAGENTA;
            case PLACE_SUBURB -> Color.PLUM;
            case PLACE_NEIGHBOURHOOD -> Color.LAVENDER;

            default -> Color.BLACK; // Fallback for undefined or unused types
        };
    }


}


