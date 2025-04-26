package com.mapofdenmark.Model.Parsing;

import javafx.scene.paint.Color;

public enum ElementTypes {

    // Boundary:
    BOUNDARY_ISLAND(Color.web("#e9f3e1"),1),
    BOUNDARY_ISLET(Color.web("#e9f3e1"),1),
    BOUNDARY_JYLLAND(Color.web("#e9f3e1"),1),

    // Aeroway:

    AEROWAY_AERODROME(Color.web("e9e7e2"), 15),
    AEROWAY_APRON(Color.web("dadae0"), 15),
    AEROWAY_TAXIWAY(Color.web("bbbbcd"), 15),
    AEROWAY_RUNWAY(Color.web("bbbbcd"), 15),

    // Landuse:
    LANDUSE_RESIDENTIAL(Color.web("fbf8f3"),11),		// Beboelsesområde
    LANDUSE_FOREST(Color.web("e0f0d1"),11), 			// Skov.
    LANDUSE_MEADOW(Color.web("C8D7AB"),15),			// Græs-eng.
    LANDUSE_INDUSTRIAL(Color.web("EBDBE8"),16),		// Industriområde.
    LANDUSE_GRASS(Color.web("DEF6C0"),15),			// Græs.
    LANDUSE_RETAIL(Color.web("FFD5D0"),16),			// Købe-ting-sted.
    LANDUSE_MILITARY(Color.web("F3E3DD",0),16),			// Militærområde.
    LANDUSE_CEMETERY(Color.web("AACBAF"),16),			// Kirkegård.
    LANDUSE_ORCHARD(Color.web("8FC584"),16),			// Plantage.
    LANDUSE_ALLOTMENTS(Color.web("C9E1BF"),16),		// Kolonihaver
    LANDUSE_CONSTRUCTION(Color.web("C7C7B4"),16),		// Byggeplads.
    LANDUSE_RAILWAY(Color.web("EBDBE8"),16),    		// Tog-område
    LANDUSE_FARMLAND(Color.web("dfecd4"),13),
    LANDUSE_FARMYARD(Color.web("f5dcba"),16),	// Landbrug.
    LANDUSE_QUARRY(Color.web("e3dcd5"), 16),

    // Leisure:
    LEISURE_STADIUM(Color.web("85DBBA"),16),			// Stadion
    LEISURE_PARK(Color.web("ADD19E"),16),				// Park.
    LEISURE_PLAYGROUND(Color.web("ADD19E"),16),			// Legeplads.
    LEISURE_SPORT(Color.web("DBF7DE"),16),				// Sportsareal.
    LEISURE_SPORT_CENTRE(Color.web("dffde2"), 16),
    LEISURE_NATURE_RESERVE(Color.web("bbd5b3", 0.4), 15),

    // Natural:
    NATURAL_COASTLINE(Color.web("FFF1BA"),0), 			// Kystlinje.
    NATURAL_SCRUB(Color.web("c8d7ab"),16),				// Krat.
    NATURAL_WOOD(Color.web("ADD19E"),15),				// Træer
    NATURAL_WETLAND(Color.web("B3C6C9"),15),			// Vådområde.
    NATURAL_SAND(Color.web("FFF1BA"),16),				// Sand.
    NATURAL_HEATH(Color.web("d5d99f"),16),
    NATURAL_GRASSLAND(Color.web("cdebb0"), 16),
    NATURAL_WATER(Color.web("AAD3DF"),12),				// Almindeligt vand.

    // Amenity:
    AMENITY_PARKING(Color.web("ECECEC"),16),			// Parkering

    // Man_made:
    MAN_MADE_BREAKWATER(Color.web("B8B8B8"),14),		// Bølgebryder
    MAN_MADE_PIER(Color.web("B8B8B8"),14),			    // Mole
    MAN_MADE_EMBANKMENT(Color.web("B8B8B8"),14),   		// Dæmning
    MAN_MADE_BRIDGE(Color.web("B8B8B8"),11),            // Bro

    // Power
    POWER_POWER(Color.web("e3cbde"), 15),

    // Campsite
    CAMPSITE_CAMPSITE(Color.web("def6c0"), 15),

    // Place:
    PLACE_CITY(Color.web("DCDCDC"),12),				// En storby
    PLACE_TOWN(Color.web("DCDCDC"),13),				// En by
    PLACE_SUBURB(Color.web("DCDCDC"),14),			// En forstad,
    PLACE_NEIGHBOURHOOD(Color.web("DCDCDC"),14),	// Et nabolag

    // Waterway:
    WATERWAY_WATER_STREAM(Color.web("AAD3DF"),14),		// Bæk.
    WATERWAY_WATER_RIVER(Color.web("AAD3DF"),12),		// Flod.

    // Building:
    BUILDING_BUILDING(Color.web("f7eadc"),17), 			// Bygning.
    BUILDING_SCHOOL(Color.web("D9D0C9"),16),	        // Skole
    BUILDING_TRAIN_STATION(Color.web("DDDDE8"),16),		// Togstation.
    BUILDING_ROOF(Color.web("D8CFC8"),16),				// Tag

    // Railway:
    RAILWAY_RAIL(Color.web("999794"),13),				// Intercity tog (vidst nok).
    RAILWAY_LIGHT_RAIL(Color.web("999794"),13),			// S-tog, og lignende tog
    RAILWAY_PLATFORM(Color.web("999794"),13),			// Tog-perron


    // Highway:
    HIGHWAY_MOTORWAY(Color.web("E990A0"),8),    // Motorvej
    HIGHWAY_MOTORWAY_LINK(Color.web("E990A0"),11),
    HIGHWAY_TRUNK(Color.web("FBC0AC"),  11),       // Motor-trafikvej.
    HIGHWAY_PRIMARY(Color.web("FDD7A1"),12),
    HIGHWAY_SECONDARY(Color.web("F6FABB"),13),
    HIGHWAY_TERTIARY(Color.web("FEFEFE"),15),
    HIGHWAY_RESIDENTIAL(Color.web("F1EEE8"),16), // Vej i beboerområde.
    HIGHWAY_CYCLEWAY(Color.web("95b1db"),17),	// Cykelsti.
    HIGHWAY_FOOTWAY(Color.web("#c9b885"),16),	// Gangsti.
    HIGHWAY_SERVICE(Color.web("FEFEFE"),16),	// Serviceveje
    HIGHWAY_UNDEFINED(Color.web("FEFEFE"),13),	// Udefineret vej
    HIGHWAY_UNCLASSIFIED(Color.web("FEFEFE"),15), // Mindre veje, ikke det samme som undefined
    PEDESTRIAN_AREA(Color.web("DDDDE9"),15),	// Gå-gade-område
    HIGHWAY_PEDESTRIAN(Color.web("DDDDE9"),15),	// Gå-gade
    HIGHWAY_PATH(Color.web("#e8d8a7"),15),
    HIGHWAY_TRACK(Color.web("#d6c796"),15),

    ROUTE(Color.web("#fc149c"), 1);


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

    ElementTypes(Color color, int layer) {
        this.color = color;
        this.layer = layer;
    }

}