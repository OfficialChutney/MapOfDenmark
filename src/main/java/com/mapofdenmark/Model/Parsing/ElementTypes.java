package com.mapofdenmark.Model.Parsing;
import javafx.scene.paint.Color;

public enum ElementTypes {

    // Boundary:
    BOUNDARY_ISLAND(Color.web("FFF1BA"),1),
    BOUNDARY_ISLET(Color.web("FFF1BA"),1),
    BOUNDARY_JYLLAND(Color.web("FFF1BA"),1),

    // Aeroway:

    AEROWAY_AERODROME(Color.web("e9e7e2"), 11),
    AEROWAY_APRON(Color.web("dadae0"), 13),
    AEROWAY_TAXIWAY(Color.web("bbbbcd"), 15),
    AEROWAY_RUNWAY(Color.web("bbbbcd"), 15),

    // Landuse:
    LANDUSE_RESIDENTIAL(Color.web("E0DFDF"),14),		// Beboelsesområde
    LANDUSE_FOREST(Color.web("ADD19E"),10), 			// Skov.
    LANDUSE_MEADOW(Color.web("C8D7AB"),14),			// Græs-eng.
    LANDUSE_INDUSTRIAL(Color.web("EBDBE8"),1),		// Industriområde.
    LANDUSE_GRASS(Color.web("DEF6C0"),1),			// Græs.
    LANDUSE_RETAIL(Color.web("FFD5D0"),14),			// Købe-ting-sted.
    LANDUSE_MILITARY(Color.web("F3E3DD",0),1),			// Militærområde.
    LANDUSE_CEMETERY(Color.web("AACBAF"),14),			// Kirkegård.
    LANDUSE_ORCHARD(Color.web("8FC584"),14),			// Plantage.
    LANDUSE_ALLOTMENTS(Color.web("C9E1BF"),1),		// Kolonihaver
    LANDUSE_CONSTRUCTION(Color.web("C7C7B4"),1),		// Byggeplads.
    LANDUSE_RAILWAY(Color.web("EBDBE8"),1),    		// Tog-område
    LANDUSE_FARMLAND(Color.web("EEF0D5"),1),
    LANDUSE_FARMYARD(Color.web("f5dcba"),16),	// Landbrug.
    LANDUSE_QUARRY(Color.web("c5c3c3"), 14),

    // Leisure:
    LEISURE_STADIUM(Color.web("85DBBA"),1),			// Stadion
    LEISURE_PARK(Color.web("ADD19E"),1),				// Park.
    LEISURE_PLAYGROUND(Color.web("ADD19E"),1),			// Legeplads.
    LEISURE_SPORT(Color.web("DBF7DE"),1),				// Sportsareal.
    LEISURE_SPORT_CENTRE(Color.web("dffde2"), 11),
    LEISURE_NATURE_RESERVE(Color.web("bbd5b3"), 15),

    // Natural:
    NATURAL_COASTLINE(Color.web("FFF1BA"),0), 			// Kystlinje.
    NATURAL_SCRUB(Color.web("c8d7ab"),14),				// Krat.
    NATURAL_WOOD(Color.web("ADD19E"),1),				// Træer
    NATURAL_WETLAND(Color.web("B3C6C9"),14),			// Vådområde.
    NATURAL_SAND(Color.web("FFF1BA"),1),				// Sand.
    NATURAL_HEATH(Color.web("d5d99f"),14),
    NATURAL_GRASSLAND(Color.web("cdebb0"), 13),
    NATURAL_WATER(Color.web("AAD3DF"),14),				// Almindeligt vand.

    // Amenity:
    AMENITY_PARKING(Color.web("ECECEC"),1),			// Parkering

    // Man_made:
    MAN_MADE_BREAKWATER(Color.web("B8B8B8"),14),		// Bølgebryder
    MAN_MADE_PIER(Color.web("B8B8B8"),14),			    // Mole
    MAN_MADE_EMBANKMENT(Color.web("B8B8B8"),14),   		// Dæmning
    MAN_MADE_BRIDGE(Color.web("B8B8B8"),1),            // Bro

    // Power
    POWER_POWER(Color.web("e3cbde"), 15),

    // Campsite
    CAMPSITE_CAMPSITE(Color.web("def6c0"), 15),

    // Place:
    PLACE_CITY(Color.web("DCDCDC"),1),				// En storby
    PLACE_TOWN(Color.web("DCDCDC"),1),				// En by
    PLACE_SUBURB(Color.web("DCDCDC"),1),			// En forstad,
    PLACE_NEIGHBOURHOOD(Color.web("DCDCDC"),1),	// Et nabolag

    // Waterway:
    WATERWAY_WATER_STREAM(Color.web("AAD3DF"),15),		// Bæk.
    WATERWAY_WATER_RIVER(Color.web("AAD3DF"),14),		// Flod.

    // Building:
    BUILDING_BUILDING(Color.web("d9d0c9"),16), 			// Bygning.
    BUILDING_SCHOOL(Color.web("D9D0C9"),15),	        // Skole
    BUILDING_TRAIN_STATION(Color.web("DDDDE8"),16),		// Togstation.
    BUILDING_ROOF(Color.web("D8CFC8"),16),				// Tag

    // Railway:
    RAILWAY_RAIL(Color.web("999794"),10),				// Intercity tog (vidst nok).
    RAILWAY_LIGHT_RAIL(Color.web("999794"),10),			// S-tog, og lignende tog
    RAILWAY_PLATFORM(Color.web("999794"),10),			// Tog-perron


    // Highway:
    HIGHWAY_MOTORWAY(Color.web("E990A0"),10),    // Motorvej
    HIGHWAY_MOTORWAY_LINK(Color.web("E990A0"),12),
    HIGHWAY_TRUNK(Color.web("FBC0AC"),  10),       // Motor-trafikvej.
    HIGHWAY_PRIMARY(Color.web("FDD7A1"),15),
    HIGHWAY_SECONDARY(Color.web("F6FABB"),15),
    HIGHWAY_TERTIARY(Color.web("FEFEFE"),15),
    HIGHWAY_RESIDENTIAL(Color.web("F1EEE8"),16), // Vej i beboerområde.
    HIGHWAY_CYCLEWAY(Color.web("95b1db"),15),	// Cykelsti.
    HIGHWAY_FOOTWAY(Color.web("#c9b885"),15),	// Gangsti.
    HIGHWAY_SERVICE(Color.web("FEFEFE"),15),	// Serviceveje
    HIGHWAY_UNDEFINED(Color.web("FEFEFE"),14),	// Udefineret vej
    HIGHWAY_UNCLASSIFIED(Color.web("FEFEFE"),17), // Mindre veje, ikke det samme som undefined
    PEDESTRIAN_AREA(Color.web("DDDDE9"),16),	// Gå-gade-område
    HIGHWAY_PEDESTRIAN(Color.web("DDDDE9"),16),	// Gå-gade
    HIGHWAY_PATH(Color.web("#dbc276"),16),
    HIGHWAY_TRACK(Color.web("#d1bc7b"),16);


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
