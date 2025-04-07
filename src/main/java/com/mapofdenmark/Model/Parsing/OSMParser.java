package com.mapofdenmark.Model.Parsing;


import com.mapofdenmark.Model.Elements.Address;
import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.KDTree.KDNode;
import com.mapofdenmark.Model.KDTree.KDTree;
import com.mapofdenmark.Model.searchEngine.InvertedIndexWithTST;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;

import java.awt.geom.Point2D;
import java.util.*;

public class OSMParser extends OSMContentHandler {
    private NodeStorage nodeStorage;
    private HashMap<Long, Way> ways;
    private HashMap<Long, Relation> relations;
    private EnumMap<ElementTypes, List<Way>> enumMap;
    private EnumMap<ElementTypes, List<Way>> boundaryMap;
    private InvertedIndexWithTST InvertedIndexMap;

    private KDTree<Way> coastlines;
    private ArrayList<Point2D.Float> currentNodes;
    private ElementTypes boundary;
    private final float lonFactor = -0.56F;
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
    private final OSMReader reader;
    private Bound mapBound;
    private Address currentAddress;


    public OSMParser(OSMReader reader) {
        this.reader = reader;
    }


    @Override
    public void startDocument() throws SAXException {
        nodeStorage = new NodeStorage();
        ways = new HashMap<>();
        relations = new HashMap<>();
        currentNodes = new ArrayList<>();
        enumMap = new EnumMap<>(ElementTypes.class);
        boundaryMap = new EnumMap<>(ElementTypes.class);
        InvertedIndexMap = new InvertedIndexWithTST();
        clearValues();

        for (ElementTypes values : ElementTypes.values()) {

            if (values.name().startsWith("BOUNDARY_")) {

                boundaryMap.put(values, new ArrayList<>());

            } else {
                enumMap.put(values, new ArrayList<>());

            }

        }

        System.out.println("Starting parsing");
    }

    @Override
    public void endDocument() throws SAXException {
        System.out.println("Ending parsing");
        clearValues();
        clean();
        EnumMap<ElementTypes, KDTree<Way>> KDtreemap = new EnumMap<>(ElementTypes.class);
        EnumMap<ElementTypes, KDTree<Way>> boundaryKDTreeMap = new EnumMap<>(ElementTypes.class);


        for (ElementTypes values : ElementTypes.values()) {
            if (!values.name().startsWith("BOUNDARY_")) {

                List<Way> items = enumMap.get(values);
                enumMap.remove(values);
                if (!items.isEmpty()) {
                    KDTree<Way> tree = new KDNode<>(items);
                    if(values == ElementTypes.NATURAL_COASTLINE) {
                        coastlines = tree;
                    }
                    KDtreemap.put(values, tree);
                }
            }
        }

        ElementTypes[] boundaries = {ElementTypes.BOUNDARY_ISLAND, ElementTypes.BOUNDARY_ISLET, ElementTypes.BOUNDARY_JYLLAND};

        for (ElementTypes boundary : boundaries) {
            List<Way> items = fixBoundaries(boundaryMap.get(boundary));
            if(!items.isEmpty()) {
                boundaryKDTreeMap.put(boundary,new KDNode<>(items));
            }
        }


        boundaryMap = null;
        enumMap = null;


        ContentWrapper.setBound(mapBound);
        ContentWrapper.setEnumMap(KDtreemap);
        ContentWrapper.setBoundaryMap(boundaryKDTreeMap);
        ContentWrapper.setInvertedIndexMap(InvertedIndexMap);
        reader.setFinished(true);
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

                mapBound = new Bound();
                mapBound.setLon(minLonBound * lonFactor);
                mapBound.setLon(maxLonBound * lonFactor);
                mapBound.setLat(-minLatBound);
                mapBound.setLat(-maxLatBound);

            }
            case "node" -> {
                long id = Long.parseLong(atts.getValue("id"));
                float lon = Float.parseFloat(atts.getValue("lon"));
                float lat = Float.parseFloat(atts.getValue("lat"));
                nodeStorage.addNode(id, lonFactor * lon, -lat);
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
                node.incrementCounter();
                currentNodes.add(node);
                updateBound(node);
            }
            case "member" -> {
                long id = Long.parseLong(atts.getValue("ref"));
                String type = atts.getValue("type");
                String role = atts.getValue("role");
                switch (type) {
                    case "node" -> {
                        if (nodeStorage.get(id) != null) {
                            Node node = nodeStorage.get(id);
                            currentNodes.add(node);
                            updateBound(node);
                        }
                    }
                    case "way" -> {
                        if (ways.containsKey(id)) {
                            Way way = ways.get(id);
                            currentRelation.addMember(way, role);
                            updateBound(way);


                        }
                    }
                    case "relation" -> {
                        if (relations.containsKey(id)) {
                            Relation relation = relations.get(id);
                            currentRelation.addMember(relation, role);
                            updateBound(relation);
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
        boundary = null;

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
        currentAddress = null;

    }

    public void formatItem() {
        if (currentWay != null) {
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

        if (boundary != null) {
            if (currentWay != null) {
                boundaryMap.get(boundary).add(currentWay);
            } else if (currentRelation != null) {
                boundaryMap.get(boundary).add(currentRelation);
            }
        }


        if (currentAddress != null) {
            currentAddress.x = currentNode.x;
            currentAddress.y = currentNode.y;
            InvertedIndexMap.addAddress(currentAddress);
        }


        clearValues();


    }


    public void updateBound(Point2D.Float node, Way way, Relation relation) {
        if (currentWay != null && node != null) {
            currentWay.updateBound(node);
        }

        if (currentRelation != null) {

            if (node != null) {
                currentRelation.updateBound(node);
            }

            if (way != null) {
                currentRelation.updateBound(way);
            }
            if (relation != null) {
                currentRelation.updateBound(relation);
            }


        }
    }

    public void updateBound(Way way) {
        updateBound(null, way, null);
    }

    public void updateBound(Point2D.Float node) {
        updateBound(node, null, null);
    }

    public void updateBound(Relation relation) {
        updateBound(null, null, relation);
    }

    public List<Way> fixBoundaries(List<Way> boundaries) {
        List<Way> newBoundaries = new ArrayList<>(boundaries.size());
        for (Way way : boundaries) {
            if (way instanceof Relation r) {
                newBoundaries.addAll(fixUnconnectedBoundaries(r));
            } else {
                newBoundaries.add(way);
            }
        }

        return newBoundaries;

    }

    public List<Way> fixUnconnectedBoundaries(Relation relation) {

        System.out.println("Trying to fix: " + relation.name);

        List<Way> connected = new ArrayList<>();

        Set<Way> checked = new HashSet<>(); //Set to keep track og ways already fixed.

        List<Way> boundaryWays = relation.getOuter(); //Get the ways from the boundary relation

        FrontSortComparator fsc = new FrontSortComparator();

        boundaryWays.sort(fsc);

        while (!boundaryWays.isEmpty()) {
            Way prevWay = boundaryWays.getFirst(); // Get the first way. The starting way.
            boundaryWays.removeFirst(); //Remove it from the list so we dont add it to the KDTree. Same reason why we dont need to add it to the set of checked ways.
            KDTree<Way> boundaryTree = new KDNode<>(boundaryWays); //New KD Tree of the ways of the relation.
            ArrayList<Point2D.Float> nodes = new ArrayList<>(Arrays.asList(prevWay.getNodes())); // Add all nodes from the starting way

            boolean checkLastNode = true; //Wether or not the match of the node was found on the first or last node.
            while (nodes.getFirst() != nodes.getLast()) {
                Point2D.Float nodeToCheck = (checkLastNode) ? prevWay.getLastNode() : prevWay.getFirstNode();
                Way checkingWay = boundaryTree.nearestNonDuplicate(nodeToCheck, checked);

                if (nodeToCheck == checkingWay.getFirstNode()) {
                    for (int i = 1; i < checkingWay.nodes.length; i++) {
                        nodes.add(checkingWay.getNodes()[i]);
                    }
                    checkLastNode = true;
                } else if (nodeToCheck == checkingWay.getLastNode()) {
                    for (int i = checkingWay.nodes.length - 1; i >= 0; i--) {
                        nodes.add(checkingWay.getNodes()[i]);
                    }
                    checkLastNode = false;
                } else {
                    throw new RuntimeException("Couldnt find node matching" + nodeToCheck.toString());
                }

                int index = Collections.binarySearch(boundaryWays, checkingWay, fsc);
                if(index >= 0) {
                    boundaryWays.remove(checkingWay);
                }

                checked.add(checkingWay);
                prevWay = checkingWay;
            }

            Way way = new Way(relation.getID());
            way.addNodes(nodes);
            way.updateBound();
            connected.add(way);
        }

        return connected;

    }


    public void setTagInfo(String key, String value) {

        if (currentNode != null) {
            switch (key) {
                case "addr:city" -> {
                    if (currentAddress == null) {
                        currentAddress = new Address();
                    }
                    currentAddress.setCity(value);

                }
                case "addr:postcode" -> {
                    if (currentAddress == null) {
                        currentAddress = new Address();
                    }
                    currentAddress.setPostalCode(value);
                }
                case "addr:housenumber" -> {
                    if (currentAddress == null) {
                        currentAddress = new Address();
                    }
                    currentAddress.setHouseNumber(value);
                }
                case "addr:street" -> {
                    if (currentAddress == null) {
                        currentAddress = new Address();
                    }
                    currentAddress.setStreet(value);
                }
                case "addr:municipality" -> {
                    if (currentAddress == null) {
                        currentAddress = new Address();
                    }
                    if(currentAddress.getCity() == null) {
                        currentAddress.setCity(value);
                    }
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
                    case "secondary", "secondary_link" -> elementType = ElementTypes.HIGHWAY_SECONDARY;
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
                    case "train_station" -> elementType = ElementTypes.BUILDING_TRAIN_STATION;
                    case "roof" -> elementType = ElementTypes.BUILDING_ROOF;
                    default -> elementType = ElementTypes.BUILDING_BUILDING;
                }
            }
            case "landuse" -> {
                switch (value) {
                    case "residential" -> elementType = ElementTypes.LANDUSE_RESIDENTIAL;
                    case "farmland" -> elementType = ElementTypes.LANDUSE_FARMLAND;
                    case "forest" -> elementType = ElementTypes.LANDUSE_FOREST;
                    case "meadow" -> elementType = ElementTypes.LANDUSE_MEADOW;
                    case "industrial" -> elementType = ElementTypes.LANDUSE_INDUSTRIAL;
                    case "grass", "recreation_ground" -> elementType = ElementTypes.LANDUSE_GRASS;
                    case "retail" -> elementType = ElementTypes.LANDUSE_RETAIL;
                    case "military" -> elementType = ElementTypes.LANDUSE_MILITARY;
                    case "cemetery" -> elementType = ElementTypes.LANDUSE_CEMETERY;
                    case "orchard" -> elementType = ElementTypes.LANDUSE_ORCHARD;
                    case "allotments" -> elementType = ElementTypes.LANDUSE_ALLOTMENTS;
                    case "construction" -> elementType = ElementTypes.LANDUSE_CONSTRUCTION;
                    case "railway" -> elementType = ElementTypes.LANDUSE_RAILWAY;
                }
            }
            case "natural" -> {
                switch (value) {
                    case "water" -> elementType = ElementTypes.NATURAL_WATER;
                    case "coastline" -> elementType = ElementTypes.NATURAL_COASTLINE;
                    case "scrub" -> elementType = ElementTypes.NATURAL_SCRUB;
                    case "wood" -> elementType = ElementTypes.NATURAL_WOOD;
                    case "wetland" -> elementType = ElementTypes.NATURAL_WETLAND;
                    case "sand" -> elementType = ElementTypes.NATURAL_SAND;
                    case "peninsula" -> {
                        if(currentRelation != null) {
                            if(currentRelation.name != null) {
                                if(currentRelation.name.equals("Jylland")) {
                                    boundary = ElementTypes.BOUNDARY_JYLLAND;
                                }
                            }
                        }
                    }
                }
            }
            case "railway" -> {
                switch (value) {
                    case "rail" -> elementType = ElementTypes.RAILWAY_RAIL;
                    case "light_rail" -> elementType = ElementTypes.RAILWAY_LIGHT_RAIL;
                    case "platform" -> elementType = ElementTypes.RAILWAY_PLATFORM;
                }
            }
            case "man_made" -> {
                switch (value) {
                    case "pier" -> elementType = ElementTypes.MAN_MADE_PIER;
                    case "bridge", "breakwater" -> elementType = ElementTypes.MAN_MADE_BRIDGE;
                    case "embankment" -> elementType = ElementTypes.MAN_MADE_EMBANKMENT;
                }
            }

            case "waterway" -> {
                switch (value) {
                    case "stream" -> elementType = ElementTypes.WATERWAY_WATER_STREAM;
                    case "river" -> elementType = ElementTypes.WATERWAY_WATER_RIVER;
                }
            }
            case "place" -> {
                switch (value) {
                    case "islet" -> boundary = ElementTypes.BOUNDARY_ISLET;
                    case "island" -> {
                        if(currentRelation != null) {
                            if(currentRelation.name == null) {
                                boundary = ElementTypes.BOUNDARY_ISLAND;
                            } else if(!currentRelation.name.equals("Vendsyssel-Thy")) {
                                boundary = ElementTypes.BOUNDARY_ISLAND;
                            }
                        }

                    }
                }

            }
            case "leisure" -> {
                switch (value) {
                    case "stadium" -> elementType = ElementTypes.LEISURE_STADIUM;
                    case "common" -> elementType = ElementTypes.LANDUSE_MEADOW;
                    case "park", "garden" -> elementType = ElementTypes.LEISURE_PARK;
                    case "playground" -> elementType = ElementTypes.LEISURE_PLAYGROUND;
                    case "golf_course", "pitch", "track" -> elementType = ElementTypes.LEISURE_SPORT;
                }
            }
            case "amenity" -> {
                switch (value) {
                    case "parking" -> elementType = ElementTypes.AMENITY_PARKING;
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
                if(currentRelation != null) currentRelation.setName(value);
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


