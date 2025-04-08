package com.mapofdenmark.Model.Parsing;


import com.mapofdenmark.Model.Elements.Address;
import com.mapofdenmark.Model.Elements.Bound;
import com.mapofdenmark.Model.Graph.GraphADT.Graph;
import com.mapofdenmark.Model.Graph.GraphADT.Road;
import com.mapofdenmark.Model.Graph.GraphADT.Intersection;
import com.mapofdenmark.Model.KDTree.KDNode;
import com.mapofdenmark.Model.KDTree.KDTree;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;

import java.awt.geom.Point2D;
import java.util.*;

public class OSMParser extends OSMContentHandler {
    private NodeStorage nodeStorage;
    private HashMap<Long, Way> ways;
    private HashMap<Long, Relation> relations;
    private EnumMap<ElementTypes, List<Way>> enumMap;
    private ArrayList<Address> addressList = new ArrayList<>(3500000);
    private Graph graph;

    private ArrayList<Point2D.Float> currentNodes;
    private Set<Long> southDenmarkIDs;
    private Set<Long> southSlesvigIDs;
    private List<Way> highWays;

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
    private int intersectionCount;

    public OSMParser(OSMReader reader) {
        this.reader = reader;
    }


    @Override
    public void startDocument() throws SAXException {
        nodeStorage = new NodeStorage();
        ways = new HashMap<>();
        relations = new HashMap<>();
        currentNodes = new ArrayList<>();
        highWays = new LinkedList<>();
        enumMap = new EnumMap<>(ElementTypes.class);
        southDenmarkIDs = new HashSet<>(Set.of(29411790L, 429676089L, 98996463L, 98996462L, 1052245273L, 98996430L, 83742472L, 142502646L, 98890407L, 98890322L, 153438570L, 71556426L, 71536305L, 71536303L, 464340787L, 71744725L, 71054714L));
        southSlesvigIDs = new HashSet<>();
        for (ElementTypes values : ElementTypes.values()) {
            enumMap.put(values, new ArrayList<>());
        }

        System.out.println("Starting parsing");
    }

    @Override
    public void endDocument() throws SAXException {
        System.out.println("Ending parsing");
        clearValues();
        clean();
        EnumMap<ElementTypes, KDTree<Way>> KDtreemap = new EnumMap<>(ElementTypes.class);

        fixCoastlines();

        for (ElementTypes values : ElementTypes.values()) {
            List<Way> items = enumMap.get(values);
            enumMap.remove(values);
            if (!items.isEmpty()) {
                KDtreemap.put(values, new KDNode<>(items));
            }
        }

        int v = 0;
        for (Way way : highWays) {
            v+=2;

            for (int i = 1; i < way.getNodes().length -1 ; i++) {
                Node n = (Node) way.getNodes()[i];
                if(n.getLinkCounter() > 1) {
                    v++;
                }
            }
        }

        graph = new Graph(v, highWays);

        for (Way highway : highWays) {

            int intersectionCounter = 0;
            ArrayList<Intersection> intersections = new ArrayList<>();
            ArrayList<Node> nodes = new ArrayList<>();

            for (Point2D.Float node : highway.getNodes()) {
                Node n = (Node) node;
                nodes.add(n);
            }
            int start = 0;
            int end = 0;
            for (Node node : nodes) {
                if (node.getLinkCounter() > 1) {
                    intersections.add(new Intersection(node));

                    if (intersectionCounter > 0) {
                        double weight = maxSpeed; //currentWay.maxSpeed;
                        graph.addEdge(new Road(intersections.get(intersectionCounter - 1), intersections.get(intersectionCounter), weight, nodes.subList(start, end+1)));
                        start = end;
                    }
                    end++;
                    intersectionCounter++;
                }
            }

        }


        enumMap = null;

        long before = System.currentTimeMillis();

        addressList.sort(Comparator.naturalOrder());
        long time = System.currentTimeMillis() - before;
        System.out.println("Time for sort is: " + time);

        reader.setContent(new ContentWrapper(KDtreemap, mapBound, addressList, graph));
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

                            if (currentRelation.getID() == 17268051L) {
                                southSlesvigIDs.add(way.getID());
                            }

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
            currentWay.addIDs(currentNode.getId());
        } else if (currentRelation != null) {
            currentRelation.addNodes(currentNodes);
        }
        if (elementType != null) {
            if (currentWay != null) {

                enumMap.get(elementType).add(currentWay);

                if (isHighway) {
                    highWays.add(currentWay);
                }

            } else if (currentRelation != null) {
                enumMap.get(elementType).add(currentRelation);
            }
        }

        if (currentAddress != null) {
            currentAddress.x = currentNode.x;
            currentAddress.y = currentNode.y;
            addressList.add(currentAddress);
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

    public void fixCoastlines() {
        ArrayList<Way> connected = new ArrayList<>();
        ArrayList<Way> unconnected = new ArrayList<>();

        for (Way way : enumMap.get(ElementTypes.NATURAL_COASTLINE)) {
            if (way.getFirstNode() == way.getLastNode()) {
                connected.add(way);
            } else {
                if (!southSlesvigIDs.contains(way.getID()) || southDenmarkIDs.contains(way.getID())) {
                    unconnected.add(way);
                }
            }
        }

        ArrayList<Way> frontSorted = new ArrayList<>(unconnected);
        ArrayList<Way> backSorted = new ArrayList<>(unconnected);

        FrontSortComparator fsc = new FrontSortComparator();
        BackSortComparator bsc = new BackSortComparator();
        System.out.println("Starting sorting of coastlines");
        long timeBefore = System.currentTimeMillis();

        frontSorted.sort(fsc);
        backSorted.sort(bsc);

        System.out.println("Sort complete. Took " + (System.currentTimeMillis() - timeBefore) + " ms");

        while (!(frontSorted.isEmpty() && backSorted.isEmpty())) {

            Way prevWay = frontSorted.getFirst();
            frontSorted.removeFirst();
            timeBefore = System.currentTimeMillis();
            int frontIndex;
            int backIndex = Collections.binarySearch(backSorted, prevWay, bsc);
            System.out.println(prevWay.getID());
            System.out.println(backSorted.get(backIndex).getID());
            //System.out.println("Binary search complete. Took: " + (System.currentTimeMillis() - timeBefore) + " ms");
            if (backSorted.get(backIndex) != prevWay) {
                for (int i = 0; i < backSorted.size(); i++) {
                    if (backSorted.get(i).getID() == prevWay.getID()) {
                        backSorted.remove(i);
                        break;
                    }
                }
            } else {
                backSorted.remove(backIndex);
            }

            ArrayList<Point2D.Float> nodes = new ArrayList<>(List.of(prevWay.getNodes()));

            while (nodes.getFirst() != nodes.getLast()) {

                frontIndex = Collections.binarySearch(frontSorted, prevWay.getLastNode(), fsc);
                backIndex = Collections.binarySearch(backSorted, prevWay.getLastNode(), bsc);

                if (frontIndex >= 0) {
                    prevWay = checkFrontWay(prevWay, frontIndex, frontSorted, backSorted, nodes, bsc);
                } else if (backIndex >= 0) {
                    prevWay = checkBackWay(prevWay, backIndex, frontSorted, backSorted, nodes, fsc);
                } else {
                    throw new RuntimeException("Could not find node which starts or ends with node: " + prevWay.getLastNode().toString());

                }
            }

            Way connectedWay = new Way(prevWay.getID());
            connectedWay.addNodes(nodes);
            connected.add(connectedWay);
            nodes = null;
            connectedWay = null;
            prevWay = null;

        }


        enumMap.remove(ElementTypes.NATURAL_COASTLINE);
        enumMap.put(ElementTypes.NATURAL_COASTLINE, connected);


        frontSorted = null;
        backSorted = null;
        connected = null;


    }

    public Way checkFrontWay(Way prevWay, int index, ArrayList<Way> frontSorted, ArrayList<Way> backSorted, ArrayList<Point2D.Float> nodes, BackSortComparator bsc) {
        Way checkingWay = frontSorted.get(index);

        if (checkingWay.getFirstNode() == prevWay.getLastNode()) {

            for (int i = 1; i < checkingWay.getNodes().length; i++) {
                nodes.add(checkingWay.getNodes()[i]);
            }


            frontSorted.remove(index);

            index = Collections.binarySearch(backSorted, checkingWay, bsc);
            if (index < 0) {
                throw new RuntimeException("Could not find the way specified!");
            }

            backSorted.remove(index);

            return checkingWay;
        }

        throw new RuntimeException("Could not find the way specified!");
    }

    public Way checkBackWay(Way prevWay, int index, ArrayList<
            Way> frontSorted, ArrayList<Way> backSorted, ArrayList<Point2D.Float> nodes, FrontSortComparator fsc) {
        Way checkingWay = backSorted.get(index);

        if (checkingWay.getLastNode() == prevWay.getLastNode()) {
            System.out.println("Backsorted");

            for (int i = checkingWay.getNodes().length - 1; i > 0; i--) {
                nodes.add(checkingWay.getNodes()[i]);
            }

            backSorted.remove(index);
            index = Collections.binarySearch(frontSorted, checkingWay, fsc);
            if (index < 0) {
                throw new RuntimeException("Could not find the way specified!");
            }

            frontSorted.remove(index);

            return checkingWay;

        }
        throw new RuntimeException("Could not find the way specified!");
    }

    public void setTagInfo(String key, String value) {

        if (currentWay != null) {
            if (southDenmarkIDs.contains(currentWay.getID())) {
                elementType = ElementTypes.NATURAL_COASTLINE;
                return;
            }
        }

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
                    currentAddress.setPostcode(Integer.parseInt(value));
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


