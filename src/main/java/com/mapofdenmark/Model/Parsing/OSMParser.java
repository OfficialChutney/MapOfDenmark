package com.mapofdenmark.Model.Parsing;


import com.mapofdenmark.Model.KDTree.KDItem;
import com.mapofdenmark.Model.KDTree.KDNode;
import com.mapofdenmark.Model.KDTree.KDTree;
import com.mapofdenmark.Model.Model;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;

import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;

public class OSMParser extends OSMContentHandler {
    private NodeStorage nodeStorage;
    private HashMap<Long, Way> ways;
    private HashMap<Long, Relation> relations;
    private EnumMap<ElementTypes, List<Way>> enumMap;

    private ArrayList<Point2D.Float> currentNodes;

    private boolean isHighway;
    private ElementTypes elementType;
    private Node currentNode;
    private Way currentWay;
    private Relation currentRelation;
    String name;
    private boolean isArea;
    private boolean forwardDirection;
    private boolean backwardDirection;
    private int maxSpeed;
    private boolean isWalkable;
    private boolean isBikeable;
    private boolean isDriveable;

    public OSMParser() {


    }


    @Override
    public void startDocument() throws SAXException {
        nodeStorage = new NodeStorage();
        ways = new HashMap<>();
        relations = new HashMap<>();
        currentNodes = new ArrayList<>();
        enumMap = new EnumMap<>(ElementTypes.class);

        for (ElementTypes values : ElementTypes.values()) {
            enumMap.put(values, new ArrayList<>());
        }

        System.out.println("Starting parsing");
    }

    @Override
    public void endDocument() throws SAXException {
        clearValues();
        clean();
        EnumMap<ElementTypes, KDTree<Way>> KDtreemap = new EnumMap<>(ElementTypes.class);
        for (ElementTypes values : ElementTypes.values()) {
            List<Way> items = enumMap.get(values);
            enumMap.remove(values);
            if (!items.isEmpty()) {
                KDtreemap.put(values, new KDNode<>(items));
            }
        }
        enumMap = null;

        for (ElementTypes values : ElementTypes.values()) {
            KDTree<Way> tree = KDtreemap.get(values);

            if (tree != null) {


                for (KDItem item : tree.getItems()) {
                    System.out.println(item.toString());
                }
            }
        }

    }

    public void clean() {
        nodeStorage.purgeReferences();
        nodeStorage = null;
        relations = null;
        ways = null;
        System.gc();
    }


    @Override
    public void startElement(String uri, String localName, String qName, Attributes atts) throws SAXException {


        switch (qName) {
            case "bounds" -> {
                float minLonBound = Float.parseFloat(atts.getValue("minlon"));
                float minLatBound = Float.parseFloat(atts.getValue("minlat"));
                float maxLonBound = Float.parseFloat(atts.getValue("maxlon"));
                float maxLatBound = Float.parseFloat(atts.getValue("maxlat"));
                Model.setMinLon(minLonBound);
                Model.setMinLat(minLatBound);
                Model.setMaxLon(maxLonBound);
                Model.setMaxLat(maxLatBound);
            }
            case "node" -> {
                long id = Long.parseLong(atts.getValue("id"));
                float lon = Float.parseFloat(atts.getValue("lon"));
                float lat = Float.parseFloat(atts.getValue("lat"));
                nodeStorage.addNode(id, lon, lat);
                currentNode = nodeStorage.get(id);
            }
            case "way" -> {
                currentWay = new Way(Long.parseLong(atts.getValue("id")));
                ways.put(currentWay.getID(), currentWay);
            }
            case "relation" -> {
                currentRelation = new Relation(Long.parseLong(atts.getValue("id")));
                relations.put(currentRelation.getID(), currentRelation);
            }
            case "nd" -> {
                Node node = nodeStorage.get(Long.parseLong(atts.getValue("ref")));
                currentNodes.add(node);
            }
            case "member" -> {
                long id = Long.parseLong(atts.getValue("ref"));
                String type = atts.getValue("type");
                String role = atts.getValue("role");
                switch (type) {
                    case "node" -> {
                        if (nodeStorage.get(id) != null) {
                            currentNodes.add(nodeStorage.get(id));
                        }
                    }
                    case "way" -> {
                        if (ways.containsKey(id)) {
                            currentRelation.addMember(ways.get(id), role);
                        }
                    }
                    case "relation" -> {
                        if (relations.containsKey(id)) {
                            currentRelation.addMember(relations.get(id), role);
                        }
                    }
                }
            }
            case "tag" -> {
                String key = atts.getValue("k").trim();
                String value = atts.getValue("v").trim();
                setTagInfo(key, value);
            }
        }


    }

    @Override
    public void endElement(String uri, String localName, String qName) throws SAXException {
        switch (qName) {
            case "node", "relation", "way" -> formatItem();
        }
    }

    public void clearValues() {
        elementType = null;

        currentNode = null;
        currentRelation = null;
        currentWay = null;
        currentNodes = new ArrayList<>();
        name = null;
        maxSpeed = 0;

        isWalkable = true;
        isBikeable = true;
        isDriveable = true;
        isHighway = false;
        isArea = false;
        backwardDirection = true;
        forwardDirection = true;
    }

    public void formatItem() {
        if (currentWay != null) {

            if (currentWay.getID() == 75672760L) {
                System.out.println(currentNodes.toString());
            }

            currentWay.addNodes(currentNodes);
        } else if (currentRelation != null) {
            currentRelation.addNodes(currentNodes);
        }
        if (elementType != null) {
            if (currentWay != null) {
                enumMap.get(elementType).add(currentWay);
            } else if (currentRelation != null) {
                enumMap.get(elementType).add(currentRelation);
            }
        }

        clearValues();


    }


    public void setTagInfo(String key, String value) {
        if (currentNode != null) {
            switch (key) {
                case "addr:city" -> {
                    //Do something with address.
                }
                case "addr:postcode" -> {
                    //Do something with address.
                }
                case "addr:housenumber" -> {
                    //Do something with address.
                }
                case "addr:street" -> {
                    //Do something with address.
                }
                case "name" -> name = value;
                case "place" -> {
                    switch (value) {
                        case "city" -> elementType = ElementTypes.PLACE_CITY;
                        case "town" -> elementType = ElementTypes.PLACE_TOWN;
                        case "suburb" -> elementType = ElementTypes.PLACE_SUBURB;
                        case "neighbourhood" -> elementType = ElementTypes.PLACE_NEIGHBOURHOOD;
                        case "square" -> isArea = true;

                    }
                }
            }
        }
        if (key.equals("population")) {
            //Might be relevant to get a city's population??
        }
        switch (key) {
            case "highway" -> {
                if (!value.equals("pier")) {
                    isHighway = true;
                }
                switch (value) {
                    case "motorway", "motorway_link" -> elementType = ElementTypes.HIGHWAY_MOTORWAY;
                    case "trunk", "trunk_link" -> elementType = ElementTypes.HIGHWAY_TRUNK;
                    case "primary", "primary_link" -> elementType = ElementTypes.HIGHWAY_PRIMARY;
                    case "secondary_link" -> elementType = ElementTypes.HIGHWAY_SECONDARY_LINK;
                    case "secondary" -> elementType = ElementTypes.HIGHWAY_SECONDARY;
                    case "tertiary", "tertiary_link" -> elementType = ElementTypes.HIGHWAY_TERTIARY;
                    case "residential" -> elementType = ElementTypes.HIGHWAY_RESIDENTIAL;
                    case "pedestrian" -> {
                        if (isArea) {
                            elementType = ElementTypes.PEDESTRIAN_AREA;
                        } else {
                            elementType = ElementTypes.HIGHWAY_PEDESTRIAN;
                        }
                    }

                    case "unclassified" -> elementType = ElementTypes.HIGHWAY_UNCLASSIFIED;
                    case "service" -> elementType = ElementTypes.HIGHWAY_SERVICE;
                    case "cycleway" -> elementType = ElementTypes.HIGHWAY_CYCLEWAY;
                    case "traffic_signal" -> {
                        //Ignore. Not relevant to save.
                    }
                    case "steps", "path", "footway", "bridleway", "track" -> elementType = ElementTypes.HIGHWAY_FOOTWAY;
                    default -> elementType = ElementTypes.HIGHWAY_UNDEFINED;
                }
            }
            case "building" -> {
                switch (value) {
                    case "school" -> elementType = ElementTypes.BUILDING_SCHOOL;
                    case "train_station" -> elementType = ElementTypes.TRAIN_STATION;
                    case "roof" -> elementType = ElementTypes.ROOF;
                    default -> elementType = ElementTypes.BUILDING;
                }
            }
            case "landuse" -> {
                switch (value) {
                    case "residential" -> elementType = ElementTypes.RESIDENTIAL;
                    case "farmland" -> elementType = ElementTypes.FARMLAND;
                    case "forest" -> elementType = ElementTypes.FOREST;
                    case "meadow" -> elementType = ElementTypes.MEADOW;
                    case "industrial" -> elementType = ElementTypes.INDUSTRIAL;
                    case "grass", "recreation_ground" -> elementType = ElementTypes.GRASS;
                    case "retail" -> elementType = ElementTypes.RETAIL;
                    case "military" -> elementType = ElementTypes.MILITARY;
                    case "cemetery" -> elementType = ElementTypes.CEMETERY;
                    case "orchard" -> elementType = ElementTypes.ORCHARD;
                    case "allotments" -> elementType = ElementTypes.ALLOTMENTS;
                    case "construction" -> elementType = ElementTypes.CONSTRUCTION;
                    case "railway" -> elementType = ElementTypes.RAILWAY;
                }
            }
            case "natural" -> {
                switch (value) {
                    case "water" -> elementType = ElementTypes.WATER;
                    case "coastline" -> elementType = ElementTypes.COASTLINE;
                    case "scrub" -> elementType = ElementTypes.SCRUB;
                    case "wood" -> elementType = ElementTypes.WOOD;
                    case "wetland" -> elementType = ElementTypes.WETLAND;
                    case "sand" -> elementType = ElementTypes.SAND;
                }
            }
            case "railway" -> {
                switch (value) {
                    case "rail" -> elementType = ElementTypes.RAIL;
                    case "light_rail" -> elementType = ElementTypes.LIGHT_RAIL;
                    case "platform" -> elementType = ElementTypes.PLATFORM;
                }
            }
            case "man_made" -> {
                switch (value) {
                    case "pier" -> elementType = ElementTypes.PIER;
                    case "bridge", "breakwater" -> elementType = ElementTypes.BRIDGE;
                    case "embankment" -> elementType = ElementTypes.EMBANKMENT;
                }
            }

            case "waterway" -> {
                switch (value) {
                    case "stream" -> elementType = ElementTypes.WATER_STREAM;
                    case "river" -> elementType = ElementTypes.WATER_RIVER;
                }
            }

            case "leisure" -> {
                switch (value) {
                    case "stadium" -> elementType = ElementTypes.STADIUM;
                    case "common" -> elementType = ElementTypes.MEADOW;
                    case "park", "garden" -> elementType = ElementTypes.PARK;
                    case "playground" -> elementType = ElementTypes.PLAYGROUND;
                    case "golf_course", "pitch", "track" -> elementType = ElementTypes.SPORT;
                }
            }
            case "amenity" -> {
                switch (value) {
                    case "parking" -> elementType = ElementTypes.PARKING;
                }
            }
            case "oneway" -> {
                switch (value) {
                    case "yes" -> backwardDirection = false;
                    case "-1" -> forwardDirection = false;
                }
            }
            case "name" -> {
                name = value;
                if (currentWay != null) currentWay.setName(value);
            }
            case "maxspeed" -> {
                try {
                    maxSpeed = Integer.parseInt(value);
                } catch (NumberFormatException e) {
                    maxSpeed = 0;
                }
            }
            case "junction" -> {
                if (value.equals("roundabout")) {
                    backwardDirection = false;
                }
            }
            case "bicycle" -> {
                switch (value) {
                    case "no" -> isBikeable = false;
                }
            }
            case "area" -> {
                isArea = true;
            }
            case "foot" -> {
                switch (value) {
                    case "no" -> isWalkable = false;

                }
            }
            case "sidewalk" -> {
                switch (value) {
                    case "none" -> isWalkable = false;
                    case "both", "right", "left" -> isWalkable = true;
                }
            }
        }
    }
}


