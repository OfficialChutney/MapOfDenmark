package com.mapofdenmark.Model.Parsing;

import javafx.scene.paint.Color;

public enum ElementTypes {

    // Boundary:
    BOUNDARY_ISLAND(Color.web("#e9f3e1"),1,1),
    BOUNDARY_ISLET(Color.web("#e9f3e1"),1,1),
    BOUNDARY_JYLLAND(Color.web("#e9f3e1"),1,1),

    // Aeroway:

    AEROWAY_AERODROME(Color.web("e9e7e2"), 15,1),
    AEROWAY_APRON(Color.web("dadae0"), 15,1),
    AEROWAY_TAXIWAY(Color.web("bbbbcd"), 15,1),
    AEROWAY_RUNWAY(Color.web("bbbbcd"), 15,1),

    // Landuse:
    LANDUSE_RESIDENTIAL(Color.web("fbf8f3"),11,1),		// Beboelsesområde
    LANDUSE_FOREST(Color.web("e0f0d1"),11,1), 			// Skov.
    LANDUSE_MEADOW(Color.web("C8D7AB"),15,1),			// Græs-eng.
    LANDUSE_INDUSTRIAL(Color.web("f2e6f0"),16,1),		// Industriområde.
    LANDUSE_GRASS(Color.web("DEF6C0"),15,1),			// Græs.
    LANDUSE_RETAIL(Color.web("FFD5D0"),16,1),			// Købe-ting-sted.
    LANDUSE_MILITARY(Color.web("F3E3DD",0),16,1),			// Militærområde.
    LANDUSE_CEMETERY(Color.web("AACBAF"),16,1),			// Kirkegård.
    LANDUSE_ORCHARD(Color.web("8FC584"),16,1),			// Plantage.
    LANDUSE_ALLOTMENTS(Color.web("C9E1BF"),16,1),		// Kolonihaver
    LANDUSE_CONSTRUCTION(Color.web("C7C7B4"),16,1),		// Byggeplads.
    LANDUSE_RAILWAY(Color.web("EBDBE8"),16,1),    		// Tog-område
    LANDUSE_FARMLAND(Color.web("dfecd4"),13,1),
    LANDUSE_FARMYARD(Color.web("f5dcba"),16,1),	// Landbrug.
    LANDUSE_QUARRY(Color.web("e3dcd5"), 16,1),

    // Leisure:
    LEISURE_STADIUM(Color.web("85DBBA"),16,1),			// Stadion
    LEISURE_PARK(Color.web("ADD19E"),16,1),				// Park.
    LEISURE_PLAYGROUND(Color.web("ADD19E"),16,1),			// Legeplads.
    LEISURE_SPORT(Color.web("DBF7DE"),16,1),				// Sportsareal.
    LEISURE_SPORT_CENTRE(Color.web("dffde2"), 16,1),
    LEISURE_NATURE_RESERVE(Color.web("bbd5b3", 0.4), 15,1),

    // Natural:
    NATURAL_COASTLINE(Color.web("FFF1BA"),0,1), 			// Kystlinje.
    NATURAL_SCRUB(Color.web("c8d7ab"),16,1),				// Krat.
    NATURAL_WOOD(Color.web("ADD19E"),15,1),				// Træer
    NATURAL_WETLAND(Color.web("B3C6C9"),15,1),			// Vådområde.
    NATURAL_SAND(Color.web("FFF1BA"),16,1),				// Sand.
    NATURAL_HEATH(Color.web("d5d99f"),16,1),
    NATURAL_GRASSLAND(Color.web("cdebb0"), 16,1),
    NATURAL_WATER(Color.web("AAD3DF"),12,1),				// Almindeligt vand.

    // Amenity:
    AMENITY_PARKING(Color.web("ECECEC"),16,1),			// Parkering

    // Man_made:
    MAN_MADE_BREAKWATER(Color.web("B8B8B8"),14,1),		// Bølgebryder
    MAN_MADE_PIER(Color.web("B8B8B8"),14,1),			    // Mole
    MAN_MADE_EMBANKMENT(Color.web("B8B8B8"),14,1),   		// Dæmning
    MAN_MADE_BRIDGE(Color.web("B8B8B8"),11,1),            // Bro

    // Power
    POWER_POWER(Color.web("e3cbde"), 15,1),

    // Campsite
    CAMPSITE_CAMPSITE(Color.web("def6c0"), 15,1),

    // Place:
    PLACE_CITY(Color.web("DCDCDC"),11,4),				// En storby
    PLACE_TOWN(Color.web("DCDCDC"),14,4),				// En by
    PLACE_SUBURB(Color.web("DCDCDC"),15,4),			// En forstad,
    PLACE_NEIGHBOURHOOD(Color.web("DCDCDC"),16,4),	// Et nabolag
    PLACE_VILLAGE(Color.web("DCDCDC"),14,4), //lille by

    // Waterway:
    WATERWAY_WATER_STREAM(Color.web("AAD3DF"),14,1),		// Bæk.
    WATERWAY_WATER_RIVER(Color.web("AAD3DF"),12,1),		// Flod.

    // Railway:
    RAILWAY_RAIL(Color.web("999794"),13,1),				// Intercity tog (vidst nok).
    RAILWAY_LIGHT_RAIL(Color.web("999794"),13,1),			// S-tog, og lignende tog
    RAILWAY_PLATFORM(Color.web("999794"),13,1),			// Tog-perron


    // Highway:
    HIGHWAY_TRUNK(Color.web("FBC0AC"),  11,1),       // Motor-trafikvej.
    HIGHWAY_RESIDENTIAL(Color.web("F1EEE8"),16,2), // Vej i beboerområde.
    HIGHWAY_CYCLEWAY(Color.web("95b1db",0),17,1),	// Cykelsti.
    HIGHWAY_FOOTWAY(Color.web("#edebe8"),16,1),	// Gangsti.
    HIGHWAY_SERVICE(Color.web("FEFEFE"),16,2),	// Serviceveje
    PEDESTRIAN_AREA(Color.web("DDDDE9"),15,1),	// Gå-gade-område
    HIGHWAY_PEDESTRIAN(Color.web("DDDDE9"),15,1),	// Gå-gade
    HIGHWAY_PATH(Color.web("#e8d8a7"),15,1),
    HIGHWAY_TRACK(Color.web("#c6d9b4"),15,2),
    HIGHWAY_UNDEFINED(Color.web("FEFEFE"),13,2),	// Udefineret vej // Proposed
    HIGHWAY_UNCLASSIFIED(Color.web("FEFEFE"),15,3), // Mindre veje, ikke det samme som undefined
    HIGHWAY_SECONDARY(Color.web("F6FABB"),13,2),
    HIGHWAY_TERTIARY(Color.web("FEFEFE"),15,3),
    HIGHWAY_PRIMARY(Color.web("FDD7A1"),11,4),
    HIGHWAY_MOTORWAY_LINK(Color.web("E990A0"),11,3),
    HIGHWAY_MOTORWAY(Color.web("E990A0"),8,4),    // Motorvej


    // Building:
    BUILDING_BUILDING(Color.web("ebe7e1"),17,1), 			// Bygning.
    BUILDING_SCHOOL(Color.web("D9D0C9"),16,1),	        // Skole
    BUILDING_TRAIN_STATION(Color.web("DDDDE8"),16,1),		// Togstation.
    BUILDING_ROOF(Color.web("D8CFC8"),16,1),				// Tag

    ROUTE(Color.web("#1a73e8"), 1,5);


    // Ikke i brug lige nu, af forskellige grunde
    //ROUTE_FERRY,		// Færgeroute.
    //HEDGE,				// Hæk.
    //HIGHWAY_PATH,		// gangsti
    //HIGHWAY_STEPS,		// Trappe.
    //WATER_DITCH,		// Grøft.
    //WATER_DITCH_TUNNEL, // Grøft-tunnel.
    //PITCH,
    //HIGHWAY_TRACK,
    //HIGHWAY_PATH,
    //UNDEFINED 			// Udefinerbar.


    public final Color color;
    public final int layer;
    public final int width;

    ElementTypes(Color color, int layer, int width) {
        this.color = color;
        this.layer = layer;
        this.width = width;
    }

}