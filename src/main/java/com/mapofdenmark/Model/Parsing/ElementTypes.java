package com.mapofdenmark.Model.Parsing;

import javafx.scene.paint.Color;

public enum ElementTypes {
    // Boundary:
    BOUNDARY_ISLAND(Color.web("#eff6be"),1),
    BOUNDARY_ISLET(Color.web("eff6be"),1),
    BOUNDARY_JYLLAND(Color.web("eff6be"),1),

    // Landuse:
    LANDUSE_RESIDENTIAL(Color.web("E0DFDF"),12),		// Beboelsesområde
    LANDUSE_FOREST(Color.web("ADD19E"),1), 			// Skov.
    LANDUSE_MEADOW(Color.web("C8D7AB"),1),			// Græs-eng.
    LANDUSE_INDUSTRIAL(Color.web("EBDBE8"),1),		// Industriområde.
    LANDUSE_GRASS(Color.web("DEF6C0"),1),			// Græs.
    LANDUSE_RETAIL(Color.web("FFD5D0"),12),			// Købe-ting-sted.
    LANDUSE_MILITARY(Color.web("F3E3DD",0.5),1),			// Militærområde.
    LANDUSE_CEMETERY(Color.web("AACBAF"),12),			// Kirkegård.
    LANDUSE_ORCHARD(Color.web("8FC584"),12),			// Plantage.
    LANDUSE_ALLOTMENTS(Color.web("C9E1BF"),1),		// Kolonihaver
    LANDUSE_CONSTRUCTION(Color.web("C7C7B4"),1),		// Byggeplads.
    LANDUSE_RAILWAY(Color.web("EBDBE8"),1),    		// Tog-område
    LANDUSE_FARMLAND(Color.web("EEF0D5"),1),
    LANDUSE_FARMYARD(Color.web("#ff0026"),16),	// Landbrug.

    // Leisure:
    LEISURE_STADIUM(Color.web("85DBBA"),1),			// Stadion
    LEISURE_PARK(Color.web("ADD19E"),1),				// Park.
    LEISURE_PLAYGROUND(Color.web("ADD19E"),1),			// Legeplads.
    LEISURE_SPORT(Color.web("DBF7DE"),1),				// Sportsareal.

    // Natural:
    NATURAL_WATER(Color.web("AAD3DF"),1),				// Almindeligt vand.
    NATURAL_COASTLINE(Color.web("FFF1BA"),0), 			// Kystlinje.
    NATURAL_SCRUB(Color.web("ADD19E"),1),				// Krat.
    NATURAL_WOOD(Color.web("ADD19E"),1),				// Træer
    NATURAL_WETLAND(Color.web("B3C6C9"),1),			// Vådområde.
    NATURAL_SAND(Color.web("FFF1BA"),1),				// Sand.

    // Amenity:
    AMENITY_PARKING(Color.web("ECECEC"),1),			// Parkering

    // Man_made:
    MAN_MADE_BREAKWATER(Color.web("B8B8B8"),14),		// Bølgebryder
    MAN_MADE_PIER(Color.web("B8B8B8"),14),			    // Mole
    MAN_MADE_EMBANKMENT(Color.web("B8B8B8"),14),   		// Dæmning
    MAN_MADE_BRIDGE(Color.web("B8B8B8"),1),            // Bro

    // Place:
    PLACE_CITY(Color.web("DCDCDC"),1),				// En storby
    PLACE_TOWN(Color.web("DCDCDC"),1),				// En by
    PLACE_SUBURB(Color.web("DCDCDC"),1),			// En forstad,
    PLACE_NEIGHBOURHOOD(Color.web("DCDCDC"),1),	// Et nabolag

    // Waterway:
    WATERWAY_WATER_STREAM(Color.web("AAD3DF"),15),		// Bæk.
    WATERWAY_WATER_RIVER(Color.web("AAD3DF"),13),		// Flod.

    // Building:
    BUILDING_BUILDING(Color.web("D8CFC8"),16), 			// Bygning.
    BUILDING_SCHOOL(Color.web("D9D0C9"),15),	        // Skole
    BUILDING_TRAIN_STATION(Color.web("DDDDE8"),16),		// Togstation.
    BUILDING_ROOF(Color.web("D8CFC8"),16),				// Tag

    // Railway:
    RAILWAY_RAIL(Color.web("999794"),1),				// Intercity tog (vidst nok).
    RAILWAY_LIGHT_RAIL(Color.web("999794"),1),			// S-tog, og lignende tog
    RAILWAY_PLATFORM(Color.web("999794"),1),			// Tog-perron


    // Highway:
    HIGHWAY_MOTORWAY(Color.web("E990A0"),6),    // Motorvej
    HIGHWAY_TRUNK(Color.web("FBC0AC"),  6),       // Motor-trafikvej.
    HIGHWAY_PRIMARY(Color.web("FDD7A1"),15),
    HIGHWAY_SECONDARY(Color.web("F6FABB"),15),
    HIGHWAY_TERTIARY(Color.web("FEFEFE"),15),
    HIGHWAY_RESIDENTIAL(Color.web("F1EEE8"),16), // Vej i beboerområde.
    HIGHWAY_CYCLEWAY(Color.web("5352FA"),15),	// Cykelsti.
    HIGHWAY_FOOTWAY(Color.web("F99A8F"),15),	// Gangsti.
    HIGHWAY_SERVICE(Color.web("FEFEFE"),15),	// Serviceveje
    HIGHWAY_UNDEFINED(Color.web("FEFEFE"),14),	// Udefineret vej
    HIGHWAY_UNCLASSIFIED(Color.web("FEFEFE"),15), // Mindre veje, ikke det samme som undefined
    PEDESTRIAN_AREA(Color.web("DDDDE9"),16),	// Gå-gade-område
    HIGHWAY_PEDESTRIAN(Color.web("DDDDE9"),16),	// Gå-gade
    HIGHWAY_PATH(Color.web("FBC0AC"),16),
    HIGHWAY_TRACK(Color.web("FBC0AC"),16);


    // Ikke i brug lige nu, af forskellige grunde
    //ROUTE_FERRY,		// Færgeroute.
    //HEDGE,				// Hæk.
    //HIGHWAY_PATH,		// gangsti
    //HIGHWAY_TRACK,		// Vandrerute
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
